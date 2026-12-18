// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.spigot;

import java.net.URLClassLoader;
import java.net.URL;
import java.util.function.BiFunction;
import org.bukkit.plugin.java.LibraryLoader;
import io.papermc.paper.plugin.entrypoint.classloader.BytecodeModifyingURLClassLoader;
import io.papermc.paper.util.MappingEnvironment;
import java.io.InputStream;
import org.yaml.snakeyaml.error.YAMLException;
import java.util.zip.ZipEntry;
import java.util.jar.JarEntry;
import java.util.List;
import java.util.logging.Logger;
import java.io.IOException;
import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.provider.util.ProviderUtil;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.entrypoint.classloader.PaperSimplePluginClassLoader;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.loader.PaperClasspathBuilder;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.bootstrap.PluginProviderContextImpl;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import com.destroystokyo.paper.utils.PaperPluginLogger;
import org.bukkit.plugin.InvalidDescriptionException;
import java.util.Locale;
import io.papermc.paper.plugin.provider.configuration.serializer.constraints.PluginConfigConstraints;
import java.nio.file.Path;
import java.util.jar.JarFile;
import org.bukkit.plugin.PluginDescriptionFile;
import io.papermc.paper.plugin.provider.type.PluginTypeFactory;

class SpigotPluginProviderFactory implements PluginTypeFactory<SpigotPluginProvider, PluginDescriptionFile>
{
    @Override
    public SpigotPluginProvider build(final JarFile file, final PluginDescriptionFile configuration, final Path source) throws InvalidDescriptionException {
        final String name = configuration.getRawName();
        if (PluginConfigConstraints.RESERVED_KEYS.contains(name.toLowerCase(Locale.ROOT))) {
            throw new InvalidDescriptionException("Restricted name, cannot use %s as a plugin name.".formatted(name));
        }
        if (name.indexOf(32) != -1) {
            throw new InvalidDescriptionException("Restricted name, cannot use 0x20 (space character) in a plugin name.");
        }
        List<Path> paperLibraryPaths;
        if (configuration.getPaperPluginLoader() != null) {
            final Logger logger = PaperPluginLogger.getLogger(configuration);
            final PaperClasspathBuilder builder = new PaperClasspathBuilder(PluginProviderContextImpl.create(configuration, ComponentLogger.logger(logger.getName()), source));
            try (final PaperSimplePluginClassLoader simplePluginClassLoader = new PaperSimplePluginClassLoader(source, file, configuration, this.getClass().getClassLoader())) {
                final PluginLoader loader = ProviderUtil.loadClass(configuration.getPaperPluginLoader(), PluginLoader.class, simplePluginClassLoader);
                loader.classloader(builder);
            }
            catch (final IOException e) {
                throw new RuntimeException(e);
            }
            paperLibraryPaths = builder.buildLibraryPaths(false);
        }
        else {
            paperLibraryPaths = null;
        }
        return new SpigotPluginProvider(source, file, configuration, paperLibraryPaths);
    }
    
    @Override
    public PluginDescriptionFile create(final JarFile file, final JarEntry config) throws InvalidDescriptionException {
        PluginDescriptionFile descriptionFile;
        try (final InputStream inputStream = file.getInputStream(config)) {
            descriptionFile = new PluginDescriptionFile(inputStream);
        }
        catch (final IOException | YAMLException ex) {
            throw new InvalidDescriptionException(ex);
        }
        return descriptionFile;
    }
    
    static {
        if (!MappingEnvironment.DISABLE_PLUGIN_REMAPPING) {
            LibraryLoader.LIBRARY_LOADER_FACTORY = (BiFunction<URL[], ClassLoader, URLClassLoader>)BytecodeModifyingURLClassLoader::new;
        }
    }
}
