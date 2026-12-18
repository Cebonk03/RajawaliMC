// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.paper;

import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.jar.JarEntry;
import io.papermc.paper.plugin.entrypoint.classloader.PaperPluginClassLoader;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import java.util.logging.Logger;
import java.io.IOException;
import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.provider.util.ProviderUtil;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.entrypoint.classloader.PaperSimplePluginClassLoader;
import io.papermc.paper.plugin.loader.PaperClasspathBuilder;
import io.papermc.paper.plugin.bootstrap.PluginProviderContextImpl;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import io.papermc.paper.plugin.configuration.PluginMeta;
import com.destroystokyo.paper.utils.PaperPluginLogger;
import java.nio.file.Path;
import java.util.jar.JarFile;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.provider.type.PluginTypeFactory;

class PaperPluginProviderFactory implements PluginTypeFactory<PaperPluginParent, PaperPluginMeta>
{
    @Override
    public PaperPluginParent build(final JarFile file, final PaperPluginMeta configuration, final Path source) {
        final Logger jul = PaperPluginLogger.getLogger(configuration);
        final ComponentLogger logger = ComponentLogger.logger(jul.getName());
        final PluginProviderContext context = PluginProviderContextImpl.create(configuration, logger, source);
        final PaperClasspathBuilder builder = new PaperClasspathBuilder(context);
        if (configuration.getLoader() != null) {
            try (final PaperSimplePluginClassLoader simplePluginClassLoader = new PaperSimplePluginClassLoader(source, file, configuration, this.getClass().getClassLoader())) {
                final PluginLoader loader = ProviderUtil.loadClass(configuration.getLoader(), PluginLoader.class, simplePluginClassLoader);
                loader.classloader(builder);
            }
            catch (final IOException e) {
                throw new RuntimeException(e);
            }
        }
        final PaperPluginClassLoader classLoader = builder.buildClassLoader(jul, source, file, configuration);
        return new PaperPluginParent(source, file, configuration, classLoader, context);
    }
    
    @Override
    public PaperPluginMeta create(final JarFile file, final JarEntry config) throws IOException {
        PaperPluginMeta configuration;
        try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(file.getInputStream(config)))) {
            configuration = PaperPluginMeta.create(bufferedReader);
        }
        return configuration;
    }
}
