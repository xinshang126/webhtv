package com.fongmi.android.tv;

import android.content.Context;

import com.fongmi.android.tv.server.impl.Process;
import com.fongmi.android.tv.lab.LabAutoStart;
import com.fongmi.android.tv.playback.PlaybackRemoteSyncer;
import com.fongmi.android.tv.remote.RemoteAgent;
import com.fongmi.android.tv.server.process.SyncAction;
import com.fongmi.android.tv.server.process.Manage;
import com.fongmi.android.tv.server.process.PlaybackProgressApi;
import com.fongmi.android.tv.server.process.PlaybackHistoryApi;
import com.fongmi.android.tv.server.process.PlaybackRecordApi;
import com.fongmi.android.tv.server.process.RemoteTrustSetup;

import com.fongmi.android.tv.server.proxy.MultiThreadProxy;
import com.github.catvod.crawler.SpiderDebug;

import java.util.List;

public final class PlatformServices {
    public static final AppExtensions EXTENSIONS = new MobileExtensions();

    private PlatformServices() {}

    public static void addRoutes(List<Process> routes) {
        routes.add(new SyncAction());
        routes.add(new Manage());
        routes.add(new PlaybackProgressApi());
        routes.add(new PlaybackHistoryApi());
        routes.add(new PlaybackRecordApi());
        routes.add(new RemoteTrustSetup());
    }

    private static void startMultiThreadProxy() {
        try {
            var snapshot = MultiThreadProxy.applyStored();
            SpiderDebug.log("proxy",
                    "multi-thread proxy enabled=%s ready=%s port=%s revision=%s",
                    snapshot.config().enabled(),
                    snapshot.ready(),
                    snapshot.actualPort(),
                    snapshot.configRevision());
        } catch (Exception e) {
            SpiderDebug.log("proxy", "multi-thread proxy start failed error=%s", e.getMessage());
        }
    }

    static void start(Context context) {
        startMultiThreadProxy();
        PlaybackRemoteSyncer.start();
        RemoteAgent.get().start();
        LabAutoStart.start(context);
    }

    static void stop() {
        MultiThreadProxy.stop();
        PlaybackRemoteSyncer.stop();
        RemoteAgent.get().stop();
    }
}
