// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type;

import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import java.util.ArrayList;
import java.nio.file.Path;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import org.jetbrains.annotations.Nullable;
import java.util.jar.JarEntry;
import java.util.Iterator;
import java.util.jar.JarFile;
import org.bukkit.plugin.PluginDescriptionFile;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import java.util.List;
import io.papermc.paper.plugin.configuration.PluginMeta;

public abstract class PluginFileType<T, C extends PluginMeta>
{
    public static final String PAPER_PLUGIN_YML = "paper-plugin.yml";
    private static final List<String> CONFIG_TYPES;
    public static final PluginFileType<PaperPluginParent, PaperPluginMeta> PAPER;
    public static final PluginFileType<SpigotPluginProvider, PluginDescriptionFile> SPIGOT;
    private static final List<PluginFileType<?, ?>> VALUES;
    private final String config;
    private final PluginTypeFactory<T, C> factory;
    
    PluginFileType(final String config, final PluginTypeFactory<T, C> factory) {
        this.config = config;
        this.factory = factory;
        PluginFileType.CONFIG_TYPES.add(config);
    }
    
    @Nullable
    public static PluginFileType<?, ?> guessType(final JarFile file) {
        for (final PluginFileType<?, ?> type : PluginFileType.VALUES) {
            final JarEntry entry = file.getJarEntry(type.config);
            if (entry != null) {
                return type;
            }
        }
        return null;
    }
    
    public T register(final EntrypointHandler entrypointHandler, final JarFile file, final Path context) throws Exception {
        final C config = this.getConfig(file);
        final T provider = this.factory.build(file, config, context);
        this.register(entrypointHandler, provider);
        return provider;
    }
    
    public C getConfig(final JarFile file) throws Exception {
        return this.factory.create(file, file.getJarEntry(this.config));
    }
    
    protected abstract void register(final EntrypointHandler p0, final T p1);
    
    public static List<String> getConfigTypes() {
        return PluginFileType.CONFIG_TYPES;
    }
    
    static {
        CONFIG_TYPES = new ArrayList<String>();
        PAPER = new PluginFileType<PaperPluginParent, PaperPluginMeta>((PluginTypeFactory)PaperPluginParent.FACTORY) {
            @Override
            protected void register(final EntrypointHandler entrypointHandler, final PaperPluginParent parent) {
                PaperPluginParent.PaperBootstrapProvider bootstrapPluginProvider = null;
                if (parent.shouldCreateBootstrap()) {
                    bootstrapPluginProvider = parent.createBootstrapProvider();
                    entrypointHandler.register(Entrypoint.BOOTSTRAPPER, bootstrapPluginProvider);
                }
                entrypointHandler.register(Entrypoint.PLUGIN, parent.createPluginProvider(bootstrapPluginProvider));
            }
        };
        SPIGOT = new PluginFileType<SpigotPluginProvider, PluginDescriptionFile>((PluginTypeFactory)SpigotPluginProvider.FACTORY) {
            @Override
            protected void register(final EntrypointHandler entrypointHandler, final SpigotPluginProvider provider) {
                entrypointHandler.register(Entrypoint.PLUGIN, provider);
            }
        };
        VALUES = List.of(PluginFileType.PAPER, (PluginFileType<PaperPluginParent, PaperPluginMeta>)PluginFileType.SPIGOT);
    }
}
