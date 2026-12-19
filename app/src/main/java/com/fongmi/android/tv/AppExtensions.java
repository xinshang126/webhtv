package com.fongmi.android.tv;

import android.app.Activity;
import android.view.View;

import androidx.fragment.app.FragmentActivity;

import com.fongmi.android.tv.player.engine.PlaySpec;
import com.fongmi.android.tv.server.proxy.ProxyStreamRegistration;

import com.fongmi.android.tv.bean.Live;
import com.fongmi.android.tv.bean.Site;
import com.fongmi.android.tv.bean.TmdbItem;
import com.fongmi.android.tv.web.ext.WebHomeExtensions;
import com.google.gson.JsonObject;
import com.fongmi.android.tv.bean.Vod;
import com.fongmi.android.tv.playback.PlaybackRecord;
import com.fongmi.android.tv.utils.AppBackup;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/** Optional event consumers. The TV build has no plugin, browser game or webhook runtime. */
public interface AppExtensions {
    default WebHomeExtensions webHome() { return WebHomeExtensions.NONE; }
    default void extendConfig(JsonObject config) {}
    default void extendLive(List<Live> lives, String spider) {}
    default Site extendSites(List<Site> sites) { return new Site(); }

    default void applyProxyRules() {}
    default ProxyStreamRegistration registerProxy(PlaySpec source) throws IOException { return null; }
    default boolean proxyEnabled() { return false; }
    default void showProxy(FragmentActivity activity, String url, Consumer<Boolean> callback) {}

    default AppBackup.LoginArchive createLoginArchive() throws IOException { return null; }
    default int restoreLoginArchive(File archive) throws IOException { return 0; }
    default void install() {}
    default void registerContent() {}
    default boolean handleBrowserAction(Activity activity, String action) { return false; }
    default boolean isBrowserUrl(String url) { return false; }
    default void openBrowser(Activity activity, String url, String title) {}
    default void clearPluginAudit() {}
    default void clearEpisode(String page) {}
    default void publishEpisode(String page, TmdbItem item, Vod vod) {}
    default void appForeground() {}
    default void appBackground() {}
    default void activityCreated(Activity activity) {}
    default void activityDestroyed(Activity activity) {}
    default void uiContentShown(View host) {}
    default void playbackReady(Activity activity) {}
    default void playbackResume(Activity activity) {}
    default void playbackPause(Activity activity) {}
    default void playbackPlaying(Activity activity, boolean playing) {}
    default void playbackState(Activity activity, int state) {}
    default void playbackFullscreen(Activity activity, boolean fullscreen) {}
    default void scheduleProgress(PlaybackRecord record) {}
    default void sendImmediate(PlaybackRecord record) {}
    default void sendFinalThen(PlaybackRecord record, String event) {}
    default void cancelAllProgress() {}
    default void resumed(Activity activity) {}
    default void destroyed(Activity activity) {}
    default void refreshRender(Activity activity) {}
}
