package com.fongmi.android.tv.player.engine;

import androidx.media3.common.VideoSize;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.mpvplayer.MpvPlayback;
import androidx.annotation.Nullable;

import com.fongmi.android.tv.bean.Track;
import com.fongmi.android.tv.player.mpv.MpvAutoOutputPolicy;

/** Optional engine operations used by the shared playback state machine. */
@UnstableApi
public interface MpvEngineControl extends PlayerEngine {
    void prepareTerminalRelease();
    void prepareSubtitleForNewItem(@Nullable Track track);
    void retainSubtitleSurfaceForCurrentItem();
    void completeInitialSubtitleTrackRestore();
    VideoSize getVideoSizeSnapshot();
    MpvPlayback.FrameTimingSnapshot getFrameTimingSnapshot();
    boolean isSeekBuffering();
    boolean isSurfaceDirect();
    boolean isConfiguredSurfaceDirect();
    boolean hasSubmittedVideoFrame();
    boolean isNativeOutputSelectionReady();
    void setSurfaceDirectOverride(@Nullable Boolean value);
    void setLutAllowed(boolean allowed);
    void setVulkanBackendOverride(@Nullable String value);
    void setVulkanRenderOverride(@Nullable Boolean value);
    boolean isVulkanRenderer();
    boolean shouldFallbackVulkanToStable();
    void forceMediaCodecCopy();
    boolean clearHwdecOverride();
    boolean isMediaCodecCopyOnly();
    MpvPlayback.AutoCacheBaselineResult applyAutoCacheBaseline(
            String traceId, long forwardBytes, long backBytes);
    PlayerCacheState getAutoCacheSnapshot();
    void clearAutoCacheBaseline();
    boolean updateAutomaticPreloadControl(
            boolean automatic,
            boolean resourceAllowed,
            boolean trafficAllowed);
    void requestAutomaticHlsPreload(long positionMs);
    MpvPlayback.AutoHlsBitrateResult applyAutoHlsBitrate(
            String traceId, String option);
    void clearAutoHlsBitrate();
    boolean sendScriptMessage(String message, String... args);
    MpvPlayback.AutoHlsRuntimeSnapshot getAutoHlsRuntimeSnapshot();
    MpvPlayback.AutoHlsPreloadRuntimeSnapshot getAutoHlsPreloadRuntimeSnapshot();
    boolean resetDv7HandlingForNewItem();
    boolean resetDv8HandlingForNewItem();
    boolean updateDv8Handling(
            MpvAutoOutputPolicy.DolbyVisionSupport nativeDv8,
            MpvAutoOutputPolicy.DolbyVisionSupport hevcHdr10);
    boolean updateDv7Handling(
            MpvAutoOutputPolicy.DolbyVisionSupport nativeDv7,
            MpvAutoOutputPolicy.DolbyVisionSupport profile81);
    boolean prepareDv7P81Hdr10Fallback();
    boolean isDv7NativeActive();
    boolean isDv7P81Active();
    boolean isDv7Hdr10Active();
    boolean isDv7FelRequested();
    boolean isDv7FelOutputEnabled();
    boolean updateDv7FelOutputForCurrentItem();
    String getDv8HandlingOption();
    String getDv7HandlingOption();
    long getConfiguredForwardCacheBytes();
    long getConfiguredBackCacheBytes();
}
