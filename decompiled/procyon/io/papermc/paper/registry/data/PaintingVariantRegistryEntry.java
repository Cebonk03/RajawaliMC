// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.Art;
import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PaintingVariantRegistryEntry
{
    int width();
    
    int height();
    
    Component title();
    
    Component author();
    
    Key assetId();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends PaintingVariantRegistryEntry, RegistryBuilder<Art>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder height(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder title(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder author(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder assetId(final Key p0);
    }
}
