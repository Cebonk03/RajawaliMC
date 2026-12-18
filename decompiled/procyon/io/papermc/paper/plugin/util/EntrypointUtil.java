// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.util;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.provider.source.ProviderSource;
import org.slf4j.Logger;

public final class EntrypointUtil
{
    private static final Logger LOGGER;
    
    public static <I, C> void registerProvidersFromSource(final ProviderSource<I, C> source, final I contextInput) {
        try {
            final C context = source.prepareContext(contextInput);
            source.registerProviders(LaunchEntryPointHandler.INSTANCE, context);
        }
        catch (final Throwable e) {
            EntrypointUtil.LOGGER.error(e.getMessage(), e);
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
