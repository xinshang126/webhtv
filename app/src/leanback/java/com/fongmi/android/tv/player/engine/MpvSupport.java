package com.fongmi.android.tv.player.engine;

import android.content.Context;

import androidx.media3.common.Player;

import java.util.function.BiConsumer;


public final class MpvSupport {
    private MpvSupport() {}

    public static PlayerEngine create(int decode, boolean lutAllowed, Player.Listener listener,
                                      BiConsumer<Integer, Integer> sizeProbe) {
        throw new IllegalArgumentException("Unsupported TV kernel");
    }

    public static boolean isBundledVulkanEnabled(Context context) {
        return false;
    }

    public static boolean isDeviceVulkan13Capable(Context context) {
        return false;
    }

    public static boolean isVulkanRendererAvailable(Context context) {
        return false;
    }
}
