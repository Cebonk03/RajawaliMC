// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.source;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.Iterator;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.util.ArrayList;
import org.slf4j.Logger;
import java.nio.file.Path;
import java.util.List;
import java.io.File;

public class FileArrayProviderSource implements ProviderSource<File[], List<Path>>
{
    public static final FileArrayProviderSource INSTANCE;
    private static final FileProviderSource FILE_PROVIDER_SOURCE;
    private static final Logger LOGGER;
    
    @Override
    public List<Path> prepareContext(final File[] context) {
        final List<Path> files = new ArrayList<Path>();
        for (int length = context.length, i = 0; i < length; ++i) {
            final File file = context[i];
            try {
                files.add(FileArrayProviderSource.FILE_PROVIDER_SOURCE.prepareContext(file.toPath()));
            }
            catch (final IllegalArgumentException ex) {}
            catch (final Exception e) {
                FileArrayProviderSource.LOGGER.error("Error preparing plugin context: " + e.getMessage(), (Throwable)e);
            }
        }
        return files;
    }
    
    @Override
    public void registerProviders(final EntrypointHandler entrypointHandler, final List<Path> context) {
        for (Path path : context) {
            try {
                FileArrayProviderSource.FILE_PROVIDER_SOURCE.registerProviders(entrypointHandler, path);
            }
            catch (final IllegalArgumentException ex) {}
            catch (final Exception e) {
                FileArrayProviderSource.LOGGER.error("Error loading plugin: " + e.getMessage(), (Throwable)e);
            }
        }
    }
    
    static {
        INSTANCE = new FileArrayProviderSource();
        FILE_PROVIDER_SOURCE = new FileProviderSource(xva$0 -> "File '%s'".formatted(xva$0));
        LOGGER = LogUtils.getClassLogger();
    }
}
