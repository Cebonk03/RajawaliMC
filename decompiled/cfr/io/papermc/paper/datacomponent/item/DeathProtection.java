/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DeathProtection {
    @Contract(value="_ -> new", pure=true)
    public static DeathProtection deathProtection(List<ConsumeEffect> deathEffects) {
        return (DeathProtection)DeathProtection.deathProtection().addEffects(deathEffects).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder deathProtection() {
        return ItemComponentTypesBridge.bridge().deathProtection();
    }

    @Contract(value="-> new", pure=true)
    public @Unmodifiable List<ConsumeEffect> deathEffects();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<DeathProtection> {
        @Contract(value="_ -> this", mutates="this")
        public Builder addEffect(ConsumeEffect var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addEffects(List<ConsumeEffect> var1);
    }
}

