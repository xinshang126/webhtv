package com.fongmi.android.tv;

import android.content.Context;

import com.fongmi.android.tv.server.impl.Process;
import com.fongmi.android.tv.server.process.Action;

import java.util.List;

public final class PlatformServices {
    public static final AppExtensions EXTENSIONS = new AppExtensions() {};

    private PlatformServices() {}

    public static void addRoutes(List<Process> routes) {
        routes.add(new Action());
    }

    static void start(Context context) {}

    static void stop() {}
}
