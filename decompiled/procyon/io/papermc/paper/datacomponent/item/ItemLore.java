// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.ComponentLike;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemLore
{
    @Contract(value = "_ -> new", pure = true)
    default ItemLore lore(final List<? extends ComponentLike> lines) {
        return lore().lines(lines).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder lore() {
        return ItemComponentTypesBridge.bridge().lore();
    }
    
    @Contract(pure = true)
    List<Component> lines();
    
    @Contract(pure = true)
    List<Component> styledLines();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemLore>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder lines(final List<? extends ComponentLike> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addLine(final ComponentLike p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addLines(final List<? extends ComponentLike> p0);
    }
}
