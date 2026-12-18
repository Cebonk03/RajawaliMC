// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.BlockType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlockItemDataProperties
{
    @Contract(value = "-> new", pure = true)
    default Builder blockItemStateProperties() {
        return ItemComponentTypesBridge.bridge().blockItemStateProperties();
    }
    
    @Contract(pure = true)
    BlockData createBlockData(final BlockType p0);
    
    @Contract(pure = true)
    BlockData applyTo(final BlockData p0);
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<BlockItemDataProperties>
    {
    }
}
