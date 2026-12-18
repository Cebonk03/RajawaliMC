// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PotDecorations
{
    @Contract(value = "_, _, _, _ -> new", pure = true)
    default PotDecorations potDecorations(final ItemType back, final ItemType left, final ItemType right, final ItemType front) {
        return potDecorations().back(back).left(left).right(right).front(front).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder potDecorations() {
        return ItemComponentTypesBridge.bridge().potDecorations();
    }
    
    @Contract(pure = true)
    ItemType back();
    
    @Contract(pure = true)
    ItemType left();
    
    @Contract(pure = true)
    ItemType right();
    
    @Contract(pure = true)
    ItemType front();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<PotDecorations>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder back(final ItemType p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder left(final ItemType p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder right(final ItemType p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder front(final ItemType p0);
    }
}
