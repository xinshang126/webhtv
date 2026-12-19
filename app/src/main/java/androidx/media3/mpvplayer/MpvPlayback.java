package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;
import androidx.media3.common.Player;

import java.util.List;

/** The shared playback UI can observe optional disc controls without linking the native player. */
public interface MpvPlayback extends Player {
    String ERROR_HLS_PLAYBACK_FAILED = "MPV_HLS_PLAYBACK_FAILED";
    String ERROR_LOAD_FAILED = "MPV_LOAD_FAILED";
    String ERROR_NETWORK_FAILED = "MPV_NETWORK_FAILED";
    String ERROR_DRM_UNSUPPORTED = "MPV_DRM_UNSUPPORTED";
    String ERROR_UNEXPECTED_IMAGE = "MPV_UNEXPECTED_IMAGE";
    String ERROR_NO_AV_DATA = "MPV_NO_AV_DATA";
    String ERROR_INVALID_MEDIA_DATA = "MPV_INVALID_MEDIA_DATA";
    String ERROR_DECODE_FAILED = "MPV_DECODE_FAILED";
    String ERROR_VIDEO_OUTPUT_FAILED = "MPV_VIDEO_OUTPUT_FAILED";

    boolean isDiscMenuActive();
    boolean isDiscMenuAvailable();
    boolean hasDiscNavigationTimeline();
    boolean hasStartedDiscNavigation();
    boolean sendDiscNav(String action);
    boolean sendDiscNavPointer(int x, int y, boolean activate);
    int getDiscRebufferCount();
    long getDiscRebufferTotalMs(long nowMs);

    public enum AutoCacheBaselineResult {
        REJECTED("rejected", false, false),
        STAGED("staged", true, true),
        APPLIED("applied", true, false),
        FAILED("failed", false, false);

        private final String label;
        private final boolean accepted;
        private final boolean staged;

        AutoCacheBaselineResult(String label, boolean accepted, boolean staged) {
            this.label = label;
            this.accepted = accepted;
            this.staged = staged;
        }

        public String label() {
            return label;
        }

        public boolean accepted() {
            return accepted;
        }

        public boolean staged() {
            return staged;
        }
    }

    public enum AutoHlsBitrateResult {
        REJECTED("rejected", false, false),
        STAGED("staged", true, true),
        APPLIED("applied", true, false),
        FAILED("failed", false, false);

        private final String label;
        private final boolean accepted;
        private final boolean staged;

        AutoHlsBitrateResult(String label, boolean accepted, boolean staged) {
            this.label = label;
            this.accepted = accepted;
            this.staged = staged;
        }

        public String label() {
            return label;
        }

        public boolean accepted() {
            return accepted;
        }

        public boolean staged() {
            return staged;
        }
    }

    public record HlsVariant(
            long bandwidthBitsPerSecond,
            long averageBandwidthBitsPerSecond,
            int width,
            int height) {

        public HlsVariant {
            bandwidthBitsPerSecond = Math.max(0, bandwidthBitsPerSecond);
            averageBandwidthBitsPerSecond = Math.max(0,
                    averageBandwidthBitsPerSecond);
            width = Math.max(0, width);
            height = Math.max(0, height);
        }

        public long selectionBitsPerSecond() {
            return bandwidthBitsPerSecond > 0
                    ? bandwidthBitsPerSecond : averageBandwidthBitsPerSecond;
        }
    }

    public record AutoHlsRuntimeSnapshot(
            boolean likelyHls,
            List<HlsVariant> variants,
            @Nullable HlsVariant selectedVariant,
            long rawInputBitsPerSecond,
            boolean rawInputRateUsable,
            boolean underrun,
            long underrunCount,
            String stagedOption,
            String acceptedOption,
            long observedBitsPerSecond,
            int observedCount) {

        public AutoHlsRuntimeSnapshot {
            variants = variants == null ? List.of() : List.copyOf(variants);
            rawInputBitsPerSecond = Math.max(0, rawInputBitsPerSecond);
            underrunCount = Math.max(0, underrunCount);
            stagedOption = stagedOption == null ? "" : stagedOption;
            acceptedOption = acceptedOption == null ? "" : acceptedOption;
            observedCount = Math.max(0, observedCount);
        }
    }

    public record AutoHlsPreloadRuntimeSnapshot(
            boolean preloadConfigured,
            boolean vod,
            long upstreamBitsPerSecond,
            boolean throughputKnown,
            boolean throughputFresh,
            long throughputSampleAtElapsedMs,
            long throughputAgeMs,
            int acceptedThroughputSamples,
            int rejectedThroughputSamples,
            String lastThroughputRejectReason,
            int foregroundRequests,
            boolean cacheEnabled,
            boolean cacheStorageKnown,
            boolean cacheBudgetAvailable,
            boolean cacheCircuitOpen,
            long cachePhysicalBytes,
            long cacheReservedBytes,
            long cacheNewWriteBudgetBytes,
            long cacheEffectiveCapacityBytes,
            int preloadTasks) {

        public AutoHlsPreloadRuntimeSnapshot {
            upstreamBitsPerSecond = Math.max(0, upstreamBitsPerSecond);
            acceptedThroughputSamples = Math.max(0, acceptedThroughputSamples);
            rejectedThroughputSamples = Math.max(0, rejectedThroughputSamples);
            lastThroughputRejectReason = lastThroughputRejectReason == null
                    ? "none" : lastThroughputRejectReason;
            foregroundRequests = Math.max(0, foregroundRequests);
            cachePhysicalBytes = Math.max(0, cachePhysicalBytes);
            cacheReservedBytes = Math.max(0, cacheReservedBytes);
            cacheNewWriteBudgetBytes = Math.max(0, cacheNewWriteBudgetBytes);
            cacheEffectiveCapacityBytes = Math.max(0, cacheEffectiveCapacityBytes);
            preloadTasks = Math.max(0, preloadTasks);
        }
    }

    public record FrameTimingSnapshot(
            long decoderDroppedFrames,
            long outputDroppedFrames,
            long mistimedFrames,
            long delayedFrames,
            double avSyncSeconds,
            float contentFrameRate,
            double displayFrameRate,
            boolean observed) {
    }
}
