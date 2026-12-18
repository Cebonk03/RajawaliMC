// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import net.kyori.adventure.text.Component;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.io.IOException;
import java.net.URI;
import java.util.Map;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;

@NullMarked
@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface DatapackRegistrar extends Registrar
{
    @Contract(pure = true)
    boolean hasPackDiscovered(final String p0);
    
    @Contract(pure = true)
    DiscoveredDatapack getDiscoveredPack(final String p0);
    
    @Contract(mutates = "this")
    boolean removeDiscoveredPack(final String p0);
    
    @Contract(pure = true)
    Map<String, DiscoveredDatapack> getDiscoveredPacks();
    
    default DiscoveredDatapack discoverPack(final URI uri, final String id) throws IOException {
        return this.discoverPack(uri, id, c -> {});
    }
    
    DiscoveredDatapack discoverPack(final URI p0, final String p1, final Consumer<Configurer> p2) throws IOException;
    
    default DiscoveredDatapack discoverPack(final Path path, final String id) throws IOException {
        return this.discoverPack(path, id, c -> {});
    }
    
    DiscoveredDatapack discoverPack(final Path p0, final String p1, final Consumer<Configurer> p2) throws IOException;
    
    DiscoveredDatapack discoverPack(final PluginMeta p0, final URI p1, final String p2, final Consumer<Configurer> p3) throws IOException;
    
    DiscoveredDatapack discoverPack(final PluginMeta p0, final Path p1, final String p2, final Consumer<Configurer> p3) throws IOException;
    
    @ApiStatus.NonExtendable
    @ApiStatus.Experimental
    public interface Configurer
    {
        @Contract(value = "_ -> this", mutates = "this")
        Configurer title(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Configurer autoEnableOnServerStart(final boolean p0);
        
        @Contract(value = "_, _ -> this", mutates = "this")
        Configurer position(final boolean p0, final Datapack.Position p1);
    }
}
