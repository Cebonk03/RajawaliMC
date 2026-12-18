/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.Datapack;
import io.papermc.paper.datapack.DiscoveredDatapack;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface DatapackRegistrar
extends Registrar {
    @Contract(pure=true)
    public boolean hasPackDiscovered(String var1);

    @Contract(pure=true)
    public DiscoveredDatapack getDiscoveredPack(String var1);

    @Contract(mutates="this")
    public boolean removeDiscoveredPack(String var1);

    @Contract(pure=true)
    public @Unmodifiable Map<String, DiscoveredDatapack> getDiscoveredPacks();

    default public @Nullable DiscoveredDatapack discoverPack(URI uri, String id) throws IOException {
        return this.discoverPack(uri, id, (Configurer c) -> {});
    }

    public @Nullable DiscoveredDatapack discoverPack(URI var1, String var2, Consumer<Configurer> var3) throws IOException;

    default public @Nullable DiscoveredDatapack discoverPack(Path path, String id) throws IOException {
        return this.discoverPack(path, id, (Configurer c) -> {});
    }

    public @Nullable DiscoveredDatapack discoverPack(Path var1, String var2, Consumer<Configurer> var3) throws IOException;

    public @Nullable DiscoveredDatapack discoverPack(PluginMeta var1, URI var2, String var3, Consumer<Configurer> var4) throws IOException;

    public @Nullable DiscoveredDatapack discoverPack(PluginMeta var1, Path var2, String var3, Consumer<Configurer> var4) throws IOException;

    @ApiStatus.NonExtendable
    @ApiStatus.Experimental
    public static interface Configurer {
        @Contract(value="_ -> this", mutates="this")
        public Configurer title(Component var1);

        @Contract(value="_ -> this", mutates="this")
        public Configurer autoEnableOnServerStart(boolean var1);

        @Contract(value="_, _ -> this", mutates="this")
        public Configurer position(boolean var1, Datapack.Position var2);
    }
}

