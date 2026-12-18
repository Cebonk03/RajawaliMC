/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockItemDataProperties {
    @Contract(value="-> new", pure=true)
    public static Builder blockItemStateProperties() {
        return ItemComponentTypesBridge.bridge().blockItemStateProperties();
    }

    @Contract(pure=true)
    public BlockData createBlockData(BlockType var1);

    @Contract(pure=true)
    public BlockData applyTo(BlockData var1);

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<BlockItemDataProperties> {
    }
}

