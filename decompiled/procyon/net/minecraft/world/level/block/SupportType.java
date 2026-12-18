// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public enum SupportType permits SupportType$1, SupportType$2, SupportType$3
{
    FULL {
        @Override
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction face) {
            return Block.isFaceFull(state.getBlockSupportShape(level, pos), face);
        }
    }, 
    CENTER {
        private final VoxelShape CENTER_SUPPORT_SHAPE;
        
        {
            this.CENTER_SUPPORT_SHAPE = Block.column(2.0, 0.0, 10.0);
        }
        
        @Override
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction face) {
            return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(face), this.CENTER_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
        }
    }, 
    RIGID {
        private final VoxelShape RIGID_SUPPORT_SHAPE;
        
        {
            this.RIGID_SUPPORT_SHAPE = Shapes.join(Shapes.block(), Block.column(12.0, 0.0, 16.0), BooleanOp.ONLY_FIRST);
        }
        
        @Override
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction face) {
            return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(face), this.RIGID_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
        }
    };
    
    public abstract boolean isSupporting(final BlockState p0, final BlockGetter p1, final BlockPos p2, final Direction p3);
}
