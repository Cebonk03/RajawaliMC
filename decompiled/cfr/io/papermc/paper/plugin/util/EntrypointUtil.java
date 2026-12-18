/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.util;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.provider.source.ProviderSource;
import org.slf4j.Logger;

public final class EntrypointUtil {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private static transient /* synthetic */ String fUbTSNdzcr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <I, C> void registerProvidersFromSource(ProviderSource<I, C> source, I contextInput) {
        try {
            C context = source.prepareContext(contextInput);
            source.registerProviders(LaunchEntryPointHandler.INSTANCE, context);
        }
        catch (Throwable e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
}

