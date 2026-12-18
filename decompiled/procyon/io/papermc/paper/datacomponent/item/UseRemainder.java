// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface UseRemainder
{
    @Contract(value = "_ -> new", pure = true)
    default UseRemainder useRemainder(final ItemStack itemStack) {
        return ItemComponentTypesBridge.bridge().useRemainder(itemStack);
    }
    
    @Contract(value = "-> new", pure = true)
    ItemStack transformInto();
}
