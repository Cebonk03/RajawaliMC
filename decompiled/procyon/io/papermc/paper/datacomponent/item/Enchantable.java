// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Enchantable
{
    @Contract(value = "_ -> new", pure = true)
    default Enchantable enchantable(final int level) {
        return ItemComponentTypesBridge.bridge().enchantable(level);
    }
    
    @Contract(pure = true)
    int value();
}
