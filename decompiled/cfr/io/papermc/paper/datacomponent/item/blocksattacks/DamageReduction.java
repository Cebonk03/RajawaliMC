/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.blocksattacks;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.blocksattacks.BlocksAttacksBridge;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.damage.DamageType;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageReduction {
    @Contract(value="-> new", pure=true)
    public static Builder damageReduction() {
        return BlocksAttacksBridge.bridge().blocksAttacksDamageReduction();
    }

    public @Nullable RegistryKeySet<DamageType> type();

    public @Positive float horizontalBlockingAngle();

    public float base();

    public float factor();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<DamageReduction> {
        @Contract(value="_ -> this", mutates="this")
        public Builder type(RegistryKeySet<DamageType> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder horizontalBlockingAngle(@Positive float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder base(float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder factor(float var1);
    }
}

