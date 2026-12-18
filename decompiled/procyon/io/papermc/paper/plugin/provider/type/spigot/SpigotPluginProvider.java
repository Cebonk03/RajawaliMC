// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.spigot;

import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.ArrayList;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import java.util.Map;
import java.util.Iterator;
import java.util.Set;
import org.bukkit.Server;
import com.destroystokyo.paper.util.SneakyThrow;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import org.bukkit.plugin.java.PluginClassLoader;
import java.util.Collection;
import org.bukkit.plugin.UnknownDependencyException;
import java.util.HashSet;
import java.util.logging.Level;
import org.bukkit.plugin.InvalidPluginException;
import java.io.File;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.utils.PaperPluginLogger;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.ProviderStatus;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import java.util.List;
import java.util.logging.Logger;
import java.util.jar.JarFile;
import java.nio.file.Path;
import org.bukkit.plugin.java.LibraryLoader;
import org.bukkit.plugin.PluginDescriptionFile;
import io.papermc.paper.plugin.provider.type.PluginTypeFactory;
import io.papermc.paper.plugin.entrypoint.dependency.DependencyContextHolder;
import io.papermc.paper.plugin.provider.ProviderStatusHolder;
import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.provider.PluginProvider;

public class SpigotPluginProvider implements PluginProvider<JavaPlugin>, ProviderStatusHolder, DependencyContextHolder
{
    public static final PluginTypeFactory<SpigotPluginProvider, PluginDescriptionFile> FACTORY;
    private static final LibraryLoader LIBRARY_LOADER;
    private final Path path;
    private final PluginDescriptionFile description;
    private final JarFile jarFile;
    private final Logger logger;
    private final List<Path> paperLibraryPaths;
    private final ComponentLogger componentLogger;
    private ProviderStatus status;
    private DependencyContext dependencyContext;
    
    SpigotPluginProvider(final Path path, final JarFile file, final PluginDescriptionFile description, final List<Path> paperLibraryPaths) {
        this.path = path;
        this.jarFile = file;
        this.description = description;
        this.logger = PaperPluginLogger.getLogger(description);
        this.paperLibraryPaths = paperLibraryPaths;
        this.componentLogger = ComponentLogger.logger(this.logger.getName());
    }
    
    @NotNull
    @Override
    public Path getSource() {
        return this.path;
    }
    
    @Override
    public JarFile file() {
        return this.jarFile;
    }
    
    @Override
    public JavaPlugin createInstance() {
        final Server server = Bukkit.getServer();
        try {
            final File parentFile = server.getPluginsFolder();
            final File dataFolder = new File(parentFile, this.description.getName());
            final File oldDataFolder = new File(parentFile, this.description.getRawName());
            if (!dataFolder.equals(oldDataFolder)) {
                if (dataFolder.isDirectory() && oldDataFolder.isDirectory()) {
                    server.getLogger().warning(String.format("While loading %s (%s) found old-data folder: `%s' next to the new one `%s'", this.description.getFullName(), this.path, oldDataFolder, dataFolder));
                }
                else if (oldDataFolder.isDirectory() && !dataFolder.exists()) {
                    if (!oldDataFolder.renameTo(dataFolder)) {
                        throw new InvalidPluginException("Unable to rename old data folder: `" + String.valueOf(oldDataFolder) + "' to: `" + String.valueOf(dataFolder));
                    }
                    server.getLogger().log(Level.INFO, String.format("While loading %s (%s) renamed data folder: `%s' to `%s'", this.description.getFullName(), this.path, oldDataFolder, dataFolder));
                }
            }
            if (dataFolder.exists() && !dataFolder.isDirectory()) {
                throw new InvalidPluginException(String.format("Projected datafolder: `%s' for %s (%s) exists and is not a directory", dataFolder, this.description.getFullName(), this.path));
            }
            final Set<String> missingHardDependencies = new HashSet<String>(this.description.getDepend().size());
            for (final String pluginName : this.description.getDepend()) {
                if (!this.dependencyContext.hasDependency(pluginName)) {
                    missingHardDependencies.add(pluginName);
                }
            }
            if (!missingHardDependencies.isEmpty()) {
                throw new UnknownDependencyException(missingHardDependencies, this.description.getFullName());
            }
            server.getUnsafe().checkSupported(this.description);
            PluginClassLoader loader;
            try {
                loader = new PluginClassLoader(this.getClass().getClassLoader(), this.description, dataFolder, this.path.toFile(), SpigotPluginProvider.LIBRARY_LOADER.createLoader(this.description, this.paperLibraryPaths), this.jarFile, this.dependencyContext);
            }
            catch (final InvalidPluginException ex) {
                throw ex;
            }
            catch (final Throwable ex2) {
                throw new InvalidPluginException(ex2);
            }
            loader.dependencyContext = PaperPluginManagerImpl.getInstance();
            this.status = ProviderStatus.INITIALIZED;
            return loader.getPlugin();
        }
        catch (final Throwable ex3) {
            this.status = ProviderStatus.ERRORED;
            SneakyThrow.sneaky(ex3);
            throw new AssertionError();
        }
    }
    
    @Override
    public PluginDescriptionFile getMeta() {
        return this.description;
    }
    
    @Override
    public ComponentLogger getLogger() {
        return this.componentLogger;
    }
    
    @Override
    public LoadOrderConfiguration createConfiguration(@NotNull final Map<String, PluginProvider<?>> toLoad) {
        return new SpigotLoadOrderConfiguration(this, toLoad);
    }
    
    @Override
    public List<String> validateDependencies(@NotNull final DependencyContext context) {
        final List<String> missingDependencies = new ArrayList<String>();
        for (final String hardDependency : this.getMeta().getPluginDependencies()) {
            if (!context.hasDependency(hardDependency)) {
                missingDependencies.add(hardDependency);
            }
        }
        return missingDependencies;
    }
    
    @Override
    public ProviderStatus getLastProvidedStatus() {
        return this.status;
    }
    
    @Override
    public void setStatus(final ProviderStatus status) {
        this.status = status;
    }
    
    @Override
    public void setContext(final DependencyContext context) {
        this.dependencyContext = context;
    }
    
    @Override
    public String toString() {
        return "SpigotPluginProvider{path=" + String.valueOf(this.path) + ", description=" + String.valueOf(this.description) + ", jarFile=" + String.valueOf(this.jarFile) + ", status=" + String.valueOf(this.status) + ", dependencyContext=" + String.valueOf(this.dependencyContext);
    }
    
    static {
        FACTORY = new SpigotPluginProviderFactory();
        LIBRARY_LOADER = new LibraryLoader(Logger.getLogger("SpigotLibraryLoader"));
    }
}
