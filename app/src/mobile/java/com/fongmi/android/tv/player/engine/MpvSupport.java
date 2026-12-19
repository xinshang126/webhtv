package com.fongmi.android.tv.player.engine;

import android.content.Context;

import androidx.media3.common.Player;

import java.util.function.BiConsumer;

import is.xyz.mpv.MPVLib;

public final class MpvSupport {
    private MpvSupport() {}

    public static PlayerEngine create(int decode, boolean lutAllowed, Player.Listener listener,
                                      BiConsumer<Integer, Integer> sizeProbe) {
        return new MpvPlayerEngine(decode, lutAllowed, listener, sizeProbe);
    }

    public static boolean isBundledVulkanEnabled(Context context) {
        return MPVLib.isBundledVulkanEnabled(context);
    }

    public static boolean isDeviceVulkan13Capable(Context context) {
        return MPVLib.isDeviceVulkan13Capable(context);
    }

    public static boolean isVulkanRendererAvailable(Context context) {
        return MPVLib.isVulkanRendererAvailable(context);
    }
}
