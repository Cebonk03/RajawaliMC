// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.core.BlockPos;

public class MinecartCollisionContext extends EntityCollisionContext
{
    private BlockPos ingoreBelow;
    private BlockPos slopeIgnore;
    
    protected MinecartCollisionContext(final AbstractMinecart minecart, final boolean alwaysCollideWithFluid) {
        super(minecart, alwaysCollideWithFluid, false);
        this.setupContext(minecart);
    }
    
    private void setupContext(final AbstractMinecart minecart) {
        final BlockPos currentBlockPosOrRailBelow = minecart.getCurrentBlockPosOrRailBelow();
        final BlockState blockState = minecart.level().getBlockState(currentBlockPosOrRailBelow);
        final boolean isRail = BaseRailBlock.isRail(blockState);
        if (isRail) {
            this.ingoreBelow = currentBlockPosOrRailBelow.below();
            final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            if (railShape.isSlope()) {
                this.slopeIgnore = switch (railShape) {
                    case ASCENDING_EAST -> currentBlockPosOrRailBelow.east();
                    case ASCENDING_WEST -> currentBlockPosOrRailBelow.west();
                    case ASCENDING_NORTH -> currentBlockPosOrRailBelow.north();
                    case ASCENDING_SOUTH -> currentBlockPosOrRailBelow.south();
                    default -> null;
                };
            }
        }
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
        return (!pos.equals(this.ingoreBelow) && !pos.equals(this.slopeIgnore)) ? super.getCollisionShape(state, collisionGetter, pos) : Shapes.empty();
    }
}
