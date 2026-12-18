/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PotionContents {
    @Contract(value="-> new", pure=true)
    public static Builder potionContents() {
        return ItemComponentTypesBridge.bridge().potionContents();
    }

    @Contract(pure=true)
    public @Nullable PotionType potion();

    @Contract(pure=true)
    public @Nullable Color customColor();

    @Contract(pure=true)
    public @Unmodifiable List<PotionEffect> customEffects();

    @Contract(pure=true)
    public @Nullable String customName();

    @Contract(pure=true)
    public @Unmodifiable List<PotionEffect> allEffects();

    @Contract(pure=true)
    public Color computeEffectiveColor();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<PotionContents> {
        @Contract(value="_ -> this", mutates="this")
        public Builder potion(@Nullable PotionType var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder customColor(@Nullable Color var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder customName(@Nullable String var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addCustomEffect(PotionEffect var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addCustomEffects(List<PotionEffect> var1);
    }
}

