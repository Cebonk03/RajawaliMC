// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class TheEndPortalBlockEntity extends BlockEntity
{
    protected TheEndPortalBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
    }
    
    public TheEndPortalBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(BlockEntityType.END_PORTAL, pos, blockState);
    }
    
    public boolean shouldRenderFace(final Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }
}
