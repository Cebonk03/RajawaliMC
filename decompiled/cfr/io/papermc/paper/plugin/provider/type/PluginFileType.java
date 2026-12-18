/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.type;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.provider.type.PluginTypeFactory;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jetbrains.annotations.Nullable;

public abstract class PluginFileType<T, C extends PluginMeta> {
    public static final String PAPER_PLUGIN_YML = "paper-plugin.yml";
    private static final List<String> CONFIG_TYPES = new ArrayList<String>();
    public static final PluginFileType<PaperPluginParent, PaperPluginMeta> PAPER = new PluginFileType<PaperPluginParent, PaperPluginMeta>("paper-plugin.yml", PaperPluginParent.FACTORY){
        private static transient /* synthetic */ String HFTOvzxoqO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        protected void register(EntrypointHandler entrypointHandler, PaperPluginParent parent) {
            PaperPluginParent.PaperBootstrapProvider bootstrapPluginProvider = null;
            if (parent.shouldCreateBootstrap()) {
                bootstrapPluginProvider = parent.createBootstrapProvider();
                entrypointHandler.register(Entrypoint.BOOTSTRAPPER, bootstrapPluginProvider);
            }
            entrypointHandler.register(Entrypoint.PLUGIN, parent.createPluginProvider(bootstrapPluginProvider));
        }
    };
    public static final PluginFileType<SpigotPluginProvider, PluginDescriptionFile> SPIGOT = new PluginFileType<SpigotPluginProvider, PluginDescriptionFile>("plugin.yml", SpigotPluginProvider.FACTORY){
        private static transient /* synthetic */ String MoasoLavdf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        protected void register(EntrypointHandler entrypointHandler, SpigotPluginProvider provider) {
            entrypointHandler.register(Entrypoint.PLUGIN, provider);
        }
    };
    private static final List<PluginFileType<?, ?>> VALUES = List.of(PAPER, SPIGOT);
    private final String config;
    private final PluginTypeFactory<T, C> factory;

    PluginFileType(String config, PluginTypeFactory<T, C> factory) {
        this.config = config;
        this.factory = factory;
        CONFIG_TYPES.add(config);
    }

    @Nullable
    public static PluginFileType<?, ?> guessType(JarFile file) {
        for (PluginFileType<?, ?> type : VALUES) {
            JarEntry entry = file.getJarEntry(type.config);
            if (entry == null) continue;
            return type;
        }
        return null;
    }

    public T register(EntrypointHandler entrypointHandler, JarFile file, Path context) throws Exception {
        C config = this.getConfig(file);
        T provider = this.factory.build(file, config, context);
        this.register(entrypointHandler, provider);
        return provider;
    }

    public C getConfig(JarFile file) throws Exception {
        return this.factory.create(file, file.getJarEntry(this.config));
    }

    protected abstract void register(EntrypointHandler var1, T var2);

    public static List<String> getConfigTypes() {
        return CONFIG_TYPES;
    }
}

