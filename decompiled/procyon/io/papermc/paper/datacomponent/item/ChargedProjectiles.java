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
public interface ChargedProjectiles
{
    @Contract(value = "_ -> new", pure = true)
    default ChargedProjectiles chargedProjectiles(final List<ItemStack> projectiles) {
        return chargedProjectiles().addAll(projectiles).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder chargedProjectiles() {
        return ItemComponentTypesBridge.bridge().chargedProjectiles();
    }
    
    @Contract(value = "-> new", pure = true)
    List<ItemStack> projectiles();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ChargedProjectiles>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder add(final ItemStack p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addAll(final List<ItemStack> p0);
    }
}
