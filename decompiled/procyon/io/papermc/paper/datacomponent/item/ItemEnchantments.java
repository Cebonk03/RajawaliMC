// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.enchantments.Enchantment;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemEnchantments
{
    @Contract(value = "_ -> new", pure = true)
    default ItemEnchantments itemEnchantments(final Map<Enchantment, Integer> enchantments) {
        return itemEnchantments().addAll(enchantments).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder itemEnchantments() {
        return ItemComponentTypesBridge.bridge().enchantments();
    }
    
    @Contract(pure = true)
    Map<Enchantment, Integer> enchantments();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemEnchantments>
    {
        @Contract(value = "_, _ -> this", mutates = "this")
        Builder add(final Enchantment p0, final int p1);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addAll(final Map<Enchantment, Integer> p0);
    }
}
