/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.BuildableDataComponent;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Consumable
extends BuildableDataComponent<Consumable, Builder> {
    @Contract(value="-> new", pure=true)
    public static Builder consumable() {
        return ItemComponentTypesBridge.bridge().consumable();
    }

    @Contract(pure=true)
    public @NonNegative float consumeSeconds();

    @Contract(pure=true)
    public ItemUseAnimation animation();

    @Contract(pure=true)
    public Key sound();

    @Contract(pure=true)
    public boolean hasConsumeParticles();

    @Contract(pure=true)
    public @Unmodifiable List<ConsumeEffect> consumeEffects();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<Consumable> {
        @Contract(value="_ -> this", mutates="this")
        public Builder consumeSeconds(@NonNegative float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder animation(ItemUseAnimation var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder sound(Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder hasConsumeParticles(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder effects(List<ConsumeEffect> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addEffect(ConsumeEffect var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addEffects(List<ConsumeEffect> var1);
    }
}

