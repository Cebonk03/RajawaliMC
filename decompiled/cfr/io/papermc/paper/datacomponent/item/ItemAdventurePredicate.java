/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.block.BlockPredicate;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemAdventurePredicate {
    @Contract(value="_ -> new", pure=true)
    public static ItemAdventurePredicate itemAdventurePredicate(List<BlockPredicate> predicates) {
        return (ItemAdventurePredicate)ItemAdventurePredicate.itemAdventurePredicate().addPredicates(predicates).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder itemAdventurePredicate() {
        return ItemComponentTypesBridge.bridge().itemAdventurePredicate();
    }

    @Contract(pure=true)
    public @Unmodifiable List<BlockPredicate> predicates();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<ItemAdventurePredicate> {
        @Contract(value="_ -> this", mutates="this")
        public Builder addPredicate(BlockPredicate var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addPredicates(List<BlockPredicate> var1);
    }
}

