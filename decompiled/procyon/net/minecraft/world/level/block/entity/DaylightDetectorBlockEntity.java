// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class DaylightDetectorBlockEntity extends BlockEntity
{
    public DaylightDetectorBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.DAYLIGHT_DETECTOR, pos, blockState);
    }
}
