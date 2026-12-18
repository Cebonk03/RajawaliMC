// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.entity.Chicken;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ChickenVariantRegistryEntry
{
    ClientTextureAsset clientTextureAsset();
    
    Model model();
    
    public enum Model
    {
        NORMAL, 
        COLD;
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends ChickenVariantRegistryEntry, RegistryBuilder<Chicken.Variant>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder clientTextureAsset(final ClientTextureAsset p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder model(final Model p0);
    }
}
