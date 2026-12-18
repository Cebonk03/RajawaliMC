// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.java;

import net.kyori.adventure.util.Services;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import com.google.common.base.Preconditions;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.Collection;
import java.util.Collections;
import io.papermc.paper.command.brigadier.BasicCommand;
import java.util.Locale;
import org.bukkit.command.PluginCommand;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import com.destroystokyo.paper.utils.PaperPluginLogger;
import org.jetbrains.annotations.ApiStatus;
import java.net.URLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.Reader;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import java.util.logging.Logger;
import org.bukkit.configuration.file.FileConfiguration;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.PluginDescriptionFile;
import java.io.File;
import org.bukkit.Server;
import org.bukkit.plugin.PluginLoader;
import org.jspecify.annotations.NullMarked;
import org.bukkit.plugin.PluginBase;

@NullMarked
public abstract class JavaPlugin extends PluginBase
{
    private boolean isEnabled;
    private PluginLoader loader;
    private Server server;
    private File file;
    private PluginDescriptionFile description;
    private PluginMeta pluginMeta;
    private File dataFolder;
    private ClassLoader classLoader;
    private boolean naggable;
    private FileConfiguration newConfig;
    private File configFile;
    private Logger logger;
    private final LifecycleEventManager<Plugin> lifecycleEventManager;
    private boolean allowsLifecycleRegistration;
    private boolean isBeingEnabled;
    
    public JavaPlugin() {
        this.isEnabled = false;
        this.loader = null;
        this.server = null;
        this.file = null;
        this.description = null;
        this.pluginMeta = null;
        this.dataFolder = null;
        this.classLoader = null;
        this.naggable = true;
        this.newConfig = null;
        this.configFile = null;
        this.logger = null;
        this.lifecycleEventManager = Bukkit.getUnsafe().createPluginLifecycleEventManager(this, () -> this.allowsLifecycleRegistration);
        this.allowsLifecycleRegistration = true;
        this.isBeingEnabled = false;
        final ClassLoader classLoader = this.getClass().getClassLoader();
        if (classLoader instanceof final ConfiguredPluginClassLoader configuredPluginClassLoader) {
            configuredPluginClassLoader.init(this);
            return;
        }
        throw new IllegalStateException("JavaPlugin requires to be created by a valid classloader.");
    }
    
    @Deprecated(forRemoval = true)
    protected JavaPlugin(final JavaPluginLoader loader, final PluginDescriptionFile description, final File dataFolder, final File file) {
        this.isEnabled = false;
        this.loader = null;
        this.server = null;
        this.file = null;
        this.description = null;
        this.pluginMeta = null;
        this.dataFolder = null;
        this.classLoader = null;
        this.naggable = true;
        this.newConfig = null;
        this.configFile = null;
        this.logger = null;
        this.lifecycleEventManager = Bukkit.getUnsafe().createPluginLifecycleEventManager(this, () -> this.allowsLifecycleRegistration);
        this.allowsLifecycleRegistration = true;
        this.isBeingEnabled = false;
        final ClassLoader classLoader = this.getClass().getClassLoader();
        if (classLoader instanceof PluginClassLoader) {
            throw new IllegalStateException("Cannot use initialization constructor at runtime");
        }
        this.init(loader, loader.server, description, dataFolder, file, classLoader);
    }
    
    @Override
    public final File getDataFolder() {
        return this.dataFolder;
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public final PluginLoader getPluginLoader() {
        return this.loader;
    }
    
    @Override
    public final Server getServer() {
        return this.server;
    }
    
    @Override
    public final boolean isEnabled() {
        return this.isEnabled;
    }
    
    protected File getFile() {
        return this.file;
    }
    
    @Deprecated
    @Override
    public final PluginDescriptionFile getDescription() {
        return this.description;
    }
    
    @Override
    public final PluginMeta getPluginMeta() {
        return this.pluginMeta;
    }
    
    @Override
    public FileConfiguration getConfig() {
        if (this.newConfig == null) {
            this.reloadConfig();
        }
        return this.newConfig;
    }
    
    protected final Reader getTextResource(final String file) {
        final InputStream in = this.getResource(file);
        return (in == null) ? null : new InputStreamReader(in, StandardCharsets.UTF_8);
    }
    
    @Override
    public void reloadConfig() {
        this.newConfig = YamlConfiguration.loadConfiguration(this.configFile);
        final InputStream defConfigStream = this.getResource("config.yml");
        if (defConfigStream == null) {
            return;
        }
        this.newConfig.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream, StandardCharsets.UTF_8)));
    }
    
    @Override
    public void saveConfig() {
        try {
            this.getConfig().save(this.configFile);
        }
        catch (final IOException ex) {
            this.logger.log(Level.SEVERE, "Could not save config to " + String.valueOf(this.configFile), (Throwable)ex);
        }
    }
    
    @Override
    public void saveDefaultConfig() {
        if (!this.configFile.exists()) {
            this.saveResource("config.yml", false);
        }
    }
    
    @Override
    public void saveResource(String resourcePath, final boolean replace) {
        if (resourcePath == null || resourcePath.equals("")) {
            throw new IllegalArgumentException("ResourcePath cannot be null or empty");
        }
        resourcePath = resourcePath.replace('\\', '/');
        final InputStream in = this.getResource(resourcePath);
        if (in == null) {
            throw new IllegalArgumentException("The embedded resource '" + resourcePath + "' cannot be found in " + String.valueOf(this.file));
        }
        final File outFile = new File(this.dataFolder, resourcePath);
        final int lastIndex = resourcePath.lastIndexOf(47);
        final File outDir = new File(this.dataFolder, resourcePath.substring(0, (lastIndex >= 0) ? lastIndex : 0));
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        try {
            if (!outFile.exists() || replace) {
                final OutputStream out = new FileOutputStream(outFile);
                final byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
                out.close();
                in.close();
            }
            else {
                this.logger.log(Level.WARNING, "Could not save " + outFile.getName() + " to " + String.valueOf(outFile) + " because " + outFile.getName() + " already exists.");
            }
        }
        catch (final IOException ex) {
            this.logger.log(Level.SEVERE, "Could not save " + outFile.getName() + " to " + String.valueOf(outFile), (Throwable)ex);
        }
    }
    
    @Override
    public InputStream getResource(final String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }
        try {
            final URL url = this.getClassLoader().getResource(filename);
            if (url == null) {
                return null;
            }
            final URLConnection connection = url.openConnection();
            connection.setUseCaches(false);
            return connection.getInputStream();
        }
        catch (final IOException ex) {
            return null;
        }
    }
    
    protected final ClassLoader getClassLoader() {
        return this.classLoader;
    }
    
    @ApiStatus.Internal
    public final void setEnabled(final boolean enabled) {
        if (this.isEnabled != enabled) {
            this.isEnabled = enabled;
            if (this.isEnabled) {
                this.isBeingEnabled = true;
                try {
                    this.onEnable();
                }
                finally {
                    this.allowsLifecycleRegistration = false;
                    this.isBeingEnabled = false;
                }
            }
            else {
                this.onDisable();
            }
        }
    }
    
    public final void init(final PluginLoader loader, final Server server, final PluginDescriptionFile description, final File dataFolder, final File file, final ClassLoader classLoader) {
        this.init(server, description, dataFolder, file, classLoader, description, PaperPluginLogger.getLogger(description));
        this.pluginMeta = description;
    }
    
    public final void init(final Server server, final PluginDescriptionFile description, final File dataFolder, final File file, final ClassLoader classLoader, final PluginMeta configuration, final Logger logger) {
        this.loader = DummyPluginLoaderImplHolder.INSTANCE;
        this.server = server;
        this.file = file;
        this.description = description;
        this.dataFolder = dataFolder;
        this.classLoader = classLoader;
        this.configFile = new File(dataFolder, "config.yml");
        this.pluginMeta = configuration;
        this.logger = logger;
    }
    
    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        return false;
    }
    
    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
        return null;
    }
    
    public PluginCommand getCommand(final String name) {
        if (this.isBeingEnabled && !(this.pluginMeta instanceof PluginDescriptionFile)) {
            throw new UnsupportedOperationException("""
                                                    You are trying to call JavaPlugin#getCommand on a Paper plugin during startup:
                                                    you are probably trying to get a command you tried to define in paper-plugin.yml.
                                                    Paper plugins do not support YAML-based command declarations!
                                                    You can use JavaPlugin#registerCommand to define commands in Paper plugins.
                                                    Please check the documentation for more information on how to define commands in Paper plugins: https://docs.papermc.io/paper/dev/getting-started/paper-plugins#commands
                                                    """);
        }
        final String alias = name.toLowerCase(Locale.ROOT);
        PluginCommand command = this.getServer().getPluginCommand(alias);
        if (command == null || command.getPlugin() != this) {
            command = this.getServer().getPluginCommand(this.description.getName().toLowerCase(Locale.ROOT) + ":" + alias);
        }
        if (command != null && command.getPlugin() == this) {
            return command;
        }
        return null;
    }
    
    public void registerCommand(final String label, final BasicCommand basicCommand) {
        this.registerCommand(label, null, (Collection<String>)Collections.emptyList(), basicCommand);
    }
    
    public void registerCommand(final String label, final String description, final BasicCommand basicCommand) {
        this.registerCommand(label, description, (Collection<String>)Collections.emptyList(), basicCommand);
    }
    
    public void registerCommand(final String label, final Collection<String> aliases, final BasicCommand basicCommand) {
        this.registerCommand(label, null, aliases, basicCommand);
    }
    
    public void registerCommand(final String label, final String description, final Collection<String> aliases, final BasicCommand basicCommand) {
        this.getLifecycleManager().registerEventHandler((LifecycleEventType<? super Plugin, ? extends LifecycleEvent, ?>)LifecycleEvents.COMMANDS, event -> ((Commands)event.registrar()).register(label, description, aliases, basicCommand));
    }
    
    @Override
    public void onLoad() {
    }
    
    @Override
    public void onDisable() {
    }
    
    @Override
    public void onEnable() {
    }
    
    @Override
    public ChunkGenerator getDefaultWorldGenerator(final String worldName, final String id) {
        return null;
    }
    
    @Override
    public BiomeProvider getDefaultBiomeProvider(final String worldName, final String id) {
        return null;
    }
    
    @Override
    public final boolean isNaggable() {
        return this.naggable;
    }
    
    @Override
    public final void setNaggable(final boolean canNag) {
        this.naggable = canNag;
    }
    
    @Override
    public Logger getLogger() {
        return this.logger;
    }
    
    @Override
    public String toString() {
        return this.description.getFullName();
    }
    
    public static <T extends JavaPlugin> T getPlugin(final Class<T> clazz) {
        Preconditions.checkArgument(clazz != null, (Object)"Null class cannot have a plugin");
        if (!JavaPlugin.class.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException(String.valueOf(clazz) + " does not extend " + String.valueOf(JavaPlugin.class));
        }
        final ClassLoader cl = clazz.getClassLoader();
        if (!(cl instanceof ConfiguredPluginClassLoader)) {
            throw new IllegalArgumentException(String.valueOf(clazz) + " is not initialized by a " + String.valueOf(ConfiguredPluginClassLoader.class));
        }
        final ConfiguredPluginClassLoader configuredPluginClassLoader = (ConfiguredPluginClassLoader)cl;
        final JavaPlugin plugin = configuredPluginClassLoader.getPlugin();
        if (plugin == null) {
            throw new IllegalStateException("Cannot get plugin for " + String.valueOf(clazz) + " from a static initializer");
        }
        return clazz.cast(plugin);
    }
    
    public static JavaPlugin getProvidingPlugin(final Class<?> clazz) {
        Preconditions.checkArgument(clazz != null, (Object)"Null class cannot have a plugin");
        final ClassLoader cl = clazz.getClassLoader();
        if (!(cl instanceof ConfiguredPluginClassLoader)) {
            throw new IllegalArgumentException(String.valueOf(clazz) + " is not provided by a " + String.valueOf(ConfiguredPluginClassLoader.class));
        }
        final ConfiguredPluginClassLoader configuredPluginClassLoader = (ConfiguredPluginClassLoader)cl;
        final JavaPlugin plugin = configuredPluginClassLoader.getPlugin();
        if (plugin == null) {
            throw new IllegalStateException("Cannot get plugin for " + String.valueOf(clazz) + " from a static initializer");
        }
        return plugin;
    }
    
    @Override
    public final LifecycleEventManager<Plugin> getLifecycleManager() {
        return this.lifecycleEventManager;
    }
    
    private static class DummyPluginLoaderImplHolder
    {
        private static final PluginLoader INSTANCE;
        
        static {
            INSTANCE = Services.service(PluginLoader.class).orElseThrow();
        }
    }
}
