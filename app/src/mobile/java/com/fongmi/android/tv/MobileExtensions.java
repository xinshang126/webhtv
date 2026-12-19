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
import com.fongmi.android.tv.content.ContentDispatcher;
import com.fongmi.android.tv.content.GameContentHandler;
import com.fongmi.android.tv.playback.PlaybackWebhookSender;
import com.fongmi.android.tv.plugin.PluginAuditLog;
import com.fongmi.android.tv.plugin.PluginBootstrap;
import com.fongmi.android.tv.plugin.PluginController;
import com.fongmi.android.tv.plugin.PluginEpisodeContext;
import com.fongmi.android.tv.plugin.PluginEpisodePayload;
import com.fongmi.android.tv.plugin.PluginHostEvents;
import com.fongmi.android.tv.ui.web.GameWebActivity;
import com.fongmi.android.tv.utils.AppBackup;
import com.fongmi.android.tv.utils.LoginStateSync;
import com.fongmi.android.tv.utils.Task;
import com.fongmi.android.tv.setting.CustomCspSetting;
import com.fongmi.android.tv.web.ext.WebHomeExtensionRegistry;
import com.fongmi.android.tv.setting.ProxySetting;
import com.fongmi.android.tv.setting.MultiThreadProxySetting;
import com.fongmi.android.tv.server.proxy.ProxyPlaybackPolicy;
import com.fongmi.android.tv.server.proxy.MultiThreadProxy;
import com.fongmi.android.tv.ui.dialog.MultiThreadProxyDialog;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

final class MobileExtensions implements AppExtensions {
    private final PlaybackWebhookSender sender = new PlaybackWebhookSender();

    @Override
    public WebHomeExtensions webHome() {
        return WebHomeExtensionRegistry.get();
    }

    @Override
    public void extendConfig(JsonObject config) {
        CustomCspSetting.inject(config);
    }

    @Override
    public void extendLive(List<Live> lives, String spider) {
        CustomCspSetting.inject(lives, spider);
    }

    @Override
    public Site extendSites(List<Site> sites) {
        return CustomCspSetting.inject(sites).home();
    }

    @Override
    public void applyProxyRules() {
        ProxySetting.apply();
    }

    @Override
    public ProxyStreamRegistration registerProxy(PlaySpec source) throws IOException {
        var config = MultiThreadProxySetting.get();
        MultiThreadProxy.apply(config, MultiThreadProxySetting.getDomainRules());
        if (!ProxyPlaybackPolicy.shouldProxy(config.enabled(), source.getUrl(), source.getFormat())) return null;
        return MultiThreadProxy.register(source.getUrl(), source.getHeaders());
    }

    @Override
    public boolean proxyEnabled() {
        return MultiThreadProxySetting.get().enabled();
    }

    @Override
    public void showProxy(FragmentActivity activity, String url, Consumer<Boolean> callback) {
        MultiThreadProxyDialog.show(activity, url, callback::accept);
    }


    @Override
    public AppBackup.LoginArchive createLoginArchive() throws IOException {
        return LoginStateSync.createArchive();
    }

    @Override
    public int restoreLoginArchive(File archive) throws IOException {
        return LoginStateSync.restoreArchive(archive);
    }

    @Override
    public void install() {
        Task.execute(PluginBootstrap::installAndReloadQuietly);
    }

    @Override
    public void registerContent() {
        ContentDispatcher.registerHandler(new GameContentHandler());
    }

    @Override
    public boolean handleBrowserAction(Activity activity, String action) {
        return GameContentHandler.handleBrowserAction(activity, action);
    }

    @Override
    public boolean isBrowserUrl(String url) {
        return GameContentHandler.isWebUrl(url);
    }

    @Override
    public void openBrowser(Activity activity, String url, String title) {
        GameWebActivity.start(activity, url, title, null, null);
    }

    @Override
    public void clearPluginAudit() {
        PluginAuditLog.get().clear();
    }

    @Override
    public void clearEpisode(String page) {
        PluginEpisodeContext.clear(page);
    }

    @Override
    public void publishEpisode(String page, TmdbItem item, Vod vod) {
        PluginEpisodeContext.publish(page, PluginEpisodePayload.of(item, vod, null));
    }

    @Override
    public void appForeground() {
        PluginHostEvents.appForeground();
    }

    @Override
    public void appBackground() {
        PluginHostEvents.appBackground();
    }

    @Override
    public void activityCreated(Activity activity) {
        PluginHostEvents.activityCreated(activity);
    }

    @Override
    public void activityDestroyed(Activity activity) {
        PluginHostEvents.activityDestroyed(activity);
    }

    @Override
    public void uiContentShown(View host) {
        PluginHostEvents.uiContentShown(host);
    }

    @Override
    public void playbackReady(Activity activity) {
        PluginHostEvents.playbackReady(activity);
    }

    @Override
    public void playbackResume(Activity activity) {
        PluginHostEvents.playbackResume(activity);
    }

    @Override
    public void playbackPause(Activity activity) {
        PluginHostEvents.playbackPause(activity);
    }

    @Override
    public void playbackPlaying(Activity activity, boolean playing) {
        PluginHostEvents.playbackPlaying(activity, playing);
    }

    @Override
    public void playbackState(Activity activity, int state) {
        PluginHostEvents.playbackState(activity, state);
    }

    @Override
    public void playbackFullscreen(Activity activity, boolean fullscreen) {
        PluginHostEvents.playbackFullscreen(activity, fullscreen);
    }

    @Override
    public void scheduleProgress(PlaybackRecord record) {
        sender.scheduleProgress(record);
    }

    @Override
    public void sendImmediate(PlaybackRecord record) {
        sender.sendImmediate(record);
    }

    @Override
    public void sendFinalThen(PlaybackRecord record, String event) {
        sender.sendFinalThen(record, event);
    }

    @Override
    public void cancelAllProgress() {
        sender.cancelAllProgress();
    }

    @Override
    public void resumed(Activity activity) {
        PluginController.safeOnResumed(activity);
    }

    @Override
    public void destroyed(Activity activity) {
        PluginController.safeOnDestroyed(activity);
    }

    @Override
    public void refreshRender(Activity activity) {
        PluginController.get().refreshRender(activity);
    }
}
