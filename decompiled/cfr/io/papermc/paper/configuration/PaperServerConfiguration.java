/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.configuration.ServerConfiguration;
import org.spigotmc.SpigotConfig;

public class PaperServerConfiguration
implements ServerConfiguration {
    private static transient /* synthetic */ String CECezyrSXf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean isProxyOnlineMode() {
        return GlobalConfiguration.get().proxies.isProxyOnlineMode();
    }

    @Override
    public boolean isProxyEnabled() {
        return GlobalConfiguration.get().proxies.velocity.enabled || SpigotConfig.bungee;
    }
}

