/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.Map;
import org.bukkit.enchantments.Enchantment;
import org.checkerframework.common.value.qual.IntRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemEnchantments {
    @Contract(value="_ -> new", pure=true)
    public static ItemEnchantments itemEnchantments(Map<Enchantment, @IntRange(from=1L, to=255L) Integer> enchantments) {
        return (ItemEnchantments)ItemEnchantments.itemEnchantments().addAll(enchantments).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder itemEnchantments() {
        return ItemComponentTypesBridge.bridge().enchantments();
    }

    @Contract(pure=true)
    public @Unmodifiable Map<Enchantment, @IntRange(from=1L, to=255L) Integer> enchantments();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<ItemEnchantments> {
        @Contract(value="_, _ -> this", mutates="this")
        public Builder add(Enchantment var1, @IntRange(from=1L, to=255L) int var2);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(Map<Enchantment, @IntRange(from=1L, to=255L) Integer> var1);
    }
}

