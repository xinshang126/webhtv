package com.fongmi.android.tv.playback;

import com.fongmi.android.tv.BuildConfig;

import androidx.annotation.Nullable;

import com.fongmi.android.tv.PlatformServices;
import androidx.media3.common.Player;

import com.fongmi.android.tv.bean.History;
import com.fongmi.android.tv.player.PlayerManager;
import com.fongmi.android.tv.setting.Setting;

public final class PlaybackEventCollector {

    public static final String START = "playback.start";
    public static final String PROGRESS = "playback.progress";
    public static final String PAUSE = "playback.pause";
    public static final String RESUME = "playback.resume";
    public static final String STOP = "playback.stop";
    public static final String ENDED = "playback.ended";

    private static final PlaybackEventCollector INSTANCE = new PlaybackEventCollector();

    private String activeSignature;
    private boolean started;
    private boolean lastPlaying;

    private PlaybackEventCollector() {
    }

    public static PlaybackEventCollector get() {
        return INSTANCE;
    }

    public void setPlayer(@Nullable PlayerManager player) {
        PlaybackRuntime.setPlayer(player);
    }

    public void updateHistory(@Nullable History history) {
        PlaybackRuntime.updateHistory(history);
    }

    public synchronized void onProgress(@Nullable History history, @Nullable PlayerManager player) {
        updateHistory(history);
        if (!BuildConfig.MOBILE_FEATURES) return;
        PlaybackRecord record = snapshot(history, player, PROGRESS);
        if (record == null || player == null || !player.isPlaying()) return;
        if (!started) startIfNeeded(record, history);
        PlatformServices.EXTENSIONS.scheduleProgress(record);
    }

    public synchronized void onPlaybackStateChanged(@Nullable PlayerManager player, int state) {
        if (!BuildConfig.MOBILE_FEATURES) return;
        History history = current(player);
        PlaybackRecord record = snapshot(history, player, "");
        if (record == null) return;
        if (state == Player.STATE_READY && player != null && player.isPlaying()) {
            startIfNeeded(record, history);
            PlatformServices.EXTENSIONS.scheduleProgress(record.withEvent(PROGRESS));
        } else if (state == Player.STATE_ENDED) {
            if (started) PlatformServices.EXTENSIONS.sendFinalThen(record, ENDED);
            resetStarted();
        }
    }

    public synchronized void onIsPlayingChanged(@Nullable PlayerManager player, boolean isPlaying) {
        if (!BuildConfig.MOBILE_FEATURES) return;
        History history = current(player);
        PlaybackRecord record = snapshot(history, player, "");
        if (record == null) return;
        if (isPlaying) {
            if (!started) startIfNeeded(record, history);
            else if (!lastPlaying) PlatformServices.EXTENSIONS.sendImmediate(record.withEvent(RESUME));
            PlatformServices.EXTENSIONS.scheduleProgress(record.withEvent(PROGRESS));
        } else if (started && lastPlaying && player != null && player.getPlaybackState() == Player.STATE_READY) {
            PlatformServices.EXTENSIONS.sendFinalThen(record, PAUSE);
        }
        lastPlaying = isPlaying;
    }

    public synchronized void onStop(@Nullable PlayerManager player) {
        if (!BuildConfig.MOBILE_FEATURES) {
            PlaybackRuntime.clearSession();
            return;
        }
        History history = current(player);
        PlaybackRecord record = snapshot(history, player, "");
        if (record != null && started) PlatformServices.EXTENSIONS.sendFinalThen(record, STOP);
        resetStarted();
    }

    public void onHistoryDeleted(PlaybackProgressDeleteInput input, int cid) {
        if (!BuildConfig.MOBILE_FEATURES) return;
        if (input == null) return;
        PlatformServices.EXTENSIONS.sendImmediate(PlaybackRecord.deleted(input, cid));
    }

    private void startIfNeeded(PlaybackRecord record, History history) {
        String signature = signature(history);
        if (!signature.equals(activeSignature)) {
            activeSignature = signature;
            started = false;
            lastPlaying = false;
            PlatformServices.EXTENSIONS.cancelAllProgress();
        }
        if (started) return;
        PlatformServices.EXTENSIONS.sendImmediate(record.withEvent(START));
        started = true;
        lastPlaying = true;
    }

    private PlaybackRecord snapshot(@Nullable History history, @Nullable PlayerManager player, String event) {
        if (Setting.isIncognito() || !PlaybackRecord.canCreate(history)) return null;
        String sessionId = PlaybackRuntime.ensureSession(history);
        return PlaybackRecord.from(history, player, event, sessionId);
    }

    private History current(@Nullable PlayerManager player) {
        String key = null;
        try {
            key = player == null || player.isReleased() ? null : player.getKey();
        } catch (Exception ignored) {
        }
        return PlaybackRuntime.currentHistoryFor(key);
    }

    private void resetStarted() {
        started = false;
        lastPlaying = false;
        activeSignature = "";
        PlatformServices.EXTENSIONS.cancelAllProgress();
        PlaybackRuntime.clearSession();
    }

    private static String signature(History history) {
        if (history == null) return "";
        return history.getKey() + '\n' + history.getVodFlag() + '\n' + history.getVodRemarks();
    }
}
