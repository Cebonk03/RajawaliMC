// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.source;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.util.Iterator;
import io.papermc.paper.plugin.PluginInitializerManager;
import java.util.ArrayList;
import org.slf4j.Logger;
import java.nio.file.Path;
import java.util.List;

public class PluginFlagProviderSource implements ProviderSource<List<Path>, List<Path>>
{
    public static final PluginFlagProviderSource INSTANCE;
    private static final FileProviderSource FILE_PROVIDER_SOURCE;
    private static final Logger LOGGER;
    
    @Override
    public List<Path> prepareContext(final List<Path> context) {
        final List<Path> files = new ArrayList<Path>();
        for (Path path : context) {
            try {
                files.add(PluginFlagProviderSource.FILE_PROVIDER_SOURCE.prepareContext(path));
            }
            catch (final Exception e) {
                PluginFlagProviderSource.LOGGER.error("Error preparing plugin context: " + e.getMessage(), (Throwable)e);
            }
        }
        if (PluginInitializerManager.instance().pluginRemapper != null && !files.isEmpty()) {
            return PluginInitializerManager.instance().pluginRemapper.rewriteExtraPlugins(files);
        }
        return files;
    }
    
    @Override
    public void registerProviders(final EntrypointHandler entrypointHandler, final List<Path> context) {
        for (Path path : context) {
            try {
                PluginFlagProviderSource.FILE_PROVIDER_SOURCE.registerProviders(entrypointHandler, path);
            }
            catch (final Exception e) {
                PluginFlagProviderSource.LOGGER.error("Error loading plugin: " + e.getMessage(), (Throwable)e);
            }
        }
    }
    
    static {
        INSTANCE = new PluginFlagProviderSource();
        FILE_PROVIDER_SOURCE = new FileProviderSource(xva$0 -> "File '%s' specified through 'add-plugin' argument".formatted(xva$0), false);
        LOGGER = LogUtils.getClassLogger();
    }
}
