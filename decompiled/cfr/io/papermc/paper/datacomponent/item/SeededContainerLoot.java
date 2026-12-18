/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SeededContainerLoot {
    @Contract(value="_, _ -> new", pure=true)
    public static SeededContainerLoot seededContainerLoot(Key lootTableKey, long seed) {
        return (SeededContainerLoot)SeededContainerLoot.seededContainerLoot(lootTableKey).seed(seed).build();
    }

    @Contract(value="_ -> new", pure=true)
    public static Builder seededContainerLoot(Key lootTableKey) {
        return ItemComponentTypesBridge.bridge().seededContainerLoot(lootTableKey);
    }

    @Contract(pure=true)
    public Key lootTable();

    @Contract(pure=true)
    public long seed();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<SeededContainerLoot> {
        @Contract(value="_ -> this", mutates="this")
        public Builder lootTable(Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder seed(long var1);
    }
}

