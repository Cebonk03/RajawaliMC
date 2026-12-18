// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.entity.Frog;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface FrogVariantRegistryEntry
{
    ClientTextureAsset clientTextureAsset();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends FrogVariantRegistryEntry, RegistryBuilder<Frog.Variant>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder clientTextureAsset(final ClientTextureAsset p0);
    }
}
