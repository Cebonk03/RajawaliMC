// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.block.BlockPredicate;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemAdventurePredicate
{
    @Contract(value = "_ -> new", pure = true)
    default ItemAdventurePredicate itemAdventurePredicate(final List<BlockPredicate> predicates) {
        return itemAdventurePredicate().addPredicates(predicates).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder itemAdventurePredicate() {
        return ItemComponentTypesBridge.bridge().itemAdventurePredicate();
    }
    
    @Contract(pure = true)
    List<BlockPredicate> predicates();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemAdventurePredicate>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPredicate(final BlockPredicate p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPredicates(final List<BlockPredicate> p0);
    }
}
