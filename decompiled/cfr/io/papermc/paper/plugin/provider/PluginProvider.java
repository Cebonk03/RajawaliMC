/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.jar.JarFile;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public interface PluginProvider<T> {
    @NotNull
    public Path getSource();

    default public Path getFileName() {
        return this.getSource().getFileName();
    }

    default public Path getParentSource() {
        return this.getSource().getParent();
    }

    public JarFile file();

    public T createInstance();

    public PluginMeta getMeta();

    public ComponentLogger getLogger();

    public LoadOrderConfiguration createConfiguration(@NotNull Map<String, PluginProvider<?>> var1);

    public List<String> validateDependencies(@NotNull DependencyContext var1);
}

