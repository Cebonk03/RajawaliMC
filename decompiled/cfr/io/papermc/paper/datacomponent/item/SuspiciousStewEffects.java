/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.Collection;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SuspiciousStewEffects {
    @Contract(value="_ -> new", pure=true)
    public static SuspiciousStewEffects suspiciousStewEffects(Collection<SuspiciousEffectEntry> effects) {
        return (SuspiciousStewEffects)SuspiciousStewEffects.suspiciousStewEffects().addAll(effects).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder suspiciousStewEffects() {
        return ItemComponentTypesBridge.bridge().suspiciousStewEffects();
    }

    @Contract(pure=true)
    public @Unmodifiable List<SuspiciousEffectEntry> effects();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<SuspiciousStewEffects> {
        @Contract(value="_ -> this", mutates="this")
        public Builder add(SuspiciousEffectEntry var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(Collection<SuspiciousEffectEntry> var1);
    }
}

