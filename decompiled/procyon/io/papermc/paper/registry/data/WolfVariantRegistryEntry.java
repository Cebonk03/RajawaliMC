// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.entity.Wolf;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface WolfVariantRegistryEntry
{
    ClientTextureAsset angryClientTextureAsset();
    
    ClientTextureAsset wildClientTextureAsset();
    
    ClientTextureAsset tameClientTextureAsset();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends WolfVariantRegistryEntry, RegistryBuilder<Wolf.Variant>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder angryClientTextureAsset(final ClientTextureAsset p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder wildClientTextureAsset(final ClientTextureAsset p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder tameClientTextureAsset(final ClientTextureAsset p0);
    }
}
