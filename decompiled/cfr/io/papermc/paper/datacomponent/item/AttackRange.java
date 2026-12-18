/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface AttackRange {
    @Contract(value="-> new", pure=true)
    public static Builder attackRange() {
        return ItemComponentTypesBridge.bridge().attackRange();
    }

    @Contract(pure=true)
    public @Range(from=0L, to=64L) float minReach();

    @Contract(pure=true)
    public @Range(from=0L, to=64L) float maxReach();

    @Contract(pure=true)
    public @Range(from=0L, to=64L) float minCreativeReach();

    @Contract(pure=true)
    public @Range(from=0L, to=64L) float maxCreativeReach();

    @Contract(pure=true)
    public @Range(from=0L, to=1L) float hitboxMargin();

    @Contract(pure=true)
    public @Range(from=0L, to=2L) float mobFactor();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<AttackRange> {
        @Contract(value="_ -> this", mutates="this")
        public Builder minReach(@Range(from=0L, to=64L) float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder maxReach(@Range(from=0L, to=64L) float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder minCreativeReach(@Range(from=0L, to=64L) float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder maxCreativeReach(@Range(from=0L, to=64L) float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder hitboxMargin(@Range(from=0L, to=1L) float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder mobFactor(@Range(from=0L, to=2L) float var1);
    }
}

