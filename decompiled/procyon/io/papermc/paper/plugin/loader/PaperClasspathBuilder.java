// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader;

import java.util.Iterator;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.loader.library.LibraryStore;
import io.papermc.paper.plugin.loader.library.PaperLibraryStore;
import java.io.IOException;
import io.papermc.paper.plugin.entrypoint.classloader.BytecodeModifyingURLClassLoader;
import java.net.URLClassLoader;
import io.papermc.paper.util.MappingEnvironment;
import java.net.MalformedURLException;
import java.net.URL;
import io.papermc.paper.plugin.entrypoint.classloader.PaperPluginClassLoader;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import java.util.jar.JarFile;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;
import java.util.List;

public class PaperClasspathBuilder implements PluginClasspathBuilder
{
    private final List<ClassPathLibrary> libraries;
    private final PluginProviderContext context;
    
    public PaperClasspathBuilder(final PluginProviderContext context) {
        this.libraries = new ArrayList<ClassPathLibrary>();
        this.context = context;
    }
    
    @NotNull
    @Override
    public PluginProviderContext getContext() {
        return this.context;
    }
    
    @NotNull
    @Override
    public PluginClasspathBuilder addLibrary(@NotNull final ClassPathLibrary classPathLibrary) {
        this.libraries.add(classPathLibrary);
        return this;
    }
    
    public PaperPluginClassLoader buildClassLoader(final Logger logger, final Path source, final JarFile jarFile, final PaperPluginMeta configuration) {
        final List<Path> paths = this.buildLibraryPaths(true);
        final URL[] urls = new URL[paths.size()];
        for (int i = 0; i < paths.size(); ++i) {
            final Path path = paths.get(i);
            try {
                urls[i] = path.toUri().toURL();
            }
            catch (final MalformedURLException e) {
                throw new AssertionError((Object)e);
            }
        }
        try {
            final URLClassLoader libraryLoader = MappingEnvironment.DISABLE_PLUGIN_REMAPPING ? new URLClassLoader(urls, this.getClass().getClassLoader()) : new BytecodeModifyingURLClassLoader(urls, this.getClass().getClassLoader());
            return new PaperPluginClassLoader(logger, source, jarFile, configuration, this.getClass().getClassLoader(), libraryLoader);
        }
        catch (final IOException exception) {
            throw new RuntimeException(exception);
        }
    }
    
    public List<Path> buildLibraryPaths(final boolean remap) {
        final PaperLibraryStore paperLibraryStore = new PaperLibraryStore();
        for (final ClassPathLibrary library : this.libraries) {
            library.register(paperLibraryStore);
        }
        List<Path> paths = paperLibraryStore.getPaths();
        if (remap && PluginInitializerManager.instance().pluginRemapper != null) {
            paths = PluginInitializerManager.instance().pluginRemapper.remapLibraries(paths);
        }
        return paths;
    }
}
