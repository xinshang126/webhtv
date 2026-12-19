package com.fongmi.android.tv.web.ext;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.PlatformServices;
import com.fongmi.android.tv.bean.Site;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.List;

/** WebHome still needs to finish page setup when no script provider is installed. */
public interface WebHomeExtensions {
    WebHomeExtensions NONE = new WebHomeExtensions() {};

    static WebHomeExtensions current() {
        return PlatformServices.EXTENSIONS.webHome();
    }

    default void setGlobalSources(JsonElement sources, String baseUrl) {}
    default void clear() {}
    default void recordInject(WebHomeExtension extension, String siteKey, String runAt) {}
    default void recordScriptLog(JsonObject payload) {}

    default void prepare(Site site, Runnable callback) {
        if (callback != null) App.post(callback);
    }

    default void refresh(Site site, Runnable callback) {
        prepare(site, callback);
    }

    default List<WebHomeExtension> get(String siteKey) {
        return List.of();
    }

    default void describe(JsonObject result) {
        result.addProperty("enabled", false);
        result.addProperty("matched", 0);
        result.addProperty("ready", 0);
    }
}
