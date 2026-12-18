// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemArmorTrim
{
    @Contract(value = "_ -> new", pure = true)
    default Builder itemArmorTrim(final ArmorTrim armorTrim) {
        return ItemComponentTypesBridge.bridge().itemArmorTrim(armorTrim);
    }
    
    @Contract(pure = true)
    ArmorTrim armorTrim();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemArmorTrim>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder armorTrim(final ArmorTrim p0);
    }
}
