/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.blocksattacks;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.blocksattacks.BlocksAttacksBridge;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemDamageFunction {
    @Contract(value="-> new", pure=true)
    public static Builder itemDamageFunction() {
        return BlocksAttacksBridge.bridge().blocksAttacksItemDamageFunction();
    }

    public @NonNegative float threshold();

    public float base();

    public float factor();

    public int damageToApply(float var1);

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<ItemDamageFunction> {
        @Contract(value="_ -> this", mutates="this")
        public Builder threshold(@NonNegative float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder base(float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder factor(float var1);
    }
}

