/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import io.papermc.paper.registry.tag.TagKey;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlocksAttacks {
    @Contract(value="-> new", pure=true)
    public static Builder blocksAttacks() {
        return ItemComponentTypesBridge.bridge().blocksAttacks();
    }

    @Contract(pure=true)
    public @NonNegative float blockDelaySeconds();

    @Contract(pure=true)
    public @NonNegative float disableCooldownScale();

    @Contract(pure=true)
    public List<DamageReduction> damageReductions();

    @Contract(pure=true)
    public ItemDamageFunction itemDamage();

    @Contract(pure=true)
    public @Nullable TagKey<DamageType> bypassedBy();

    @Contract(pure=true)
    public @Nullable Key blockSound();

    @Contract(pure=true)
    public @Nullable Key disableSound();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<BlocksAttacks> {
        @Contract(value="_ -> this", mutates="this")
        public Builder blockDelaySeconds(@NonNegative float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder disableCooldownScale(@NonNegative float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addDamageReduction(DamageReduction var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder damageReductions(List<DamageReduction> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder itemDamage(ItemDamageFunction var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder bypassedBy(@Nullable TagKey<DamageType> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder blockSound(@Nullable Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder disableSound(@Nullable Key var1);
    }
}

