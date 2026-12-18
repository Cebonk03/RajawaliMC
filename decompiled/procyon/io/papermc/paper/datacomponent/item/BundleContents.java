// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BundleContents
{
    @Contract(value = "_ -> new", pure = true)
    default BundleContents bundleContents(final List<ItemStack> contents) {
        return ItemComponentTypesBridge.bridge().bundleContents().addAll(contents).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder bundleContents() {
        return ItemComponentTypesBridge.bridge().bundleContents();
    }
    
    @Contract(pure = true)
    List<ItemStack> contents();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<BundleContents>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder add(final ItemStack p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addAll(final List<ItemStack> p0);
    }
}
