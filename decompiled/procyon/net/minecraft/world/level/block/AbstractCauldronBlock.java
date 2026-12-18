// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.util.Util;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractCauldronBlock extends Block
{
    protected static final int FLOOR_LEVEL = 4;
    private static final VoxelShape SHAPE_INSIDE;
    protected static final VoxelShape SHAPE;
    protected final CauldronInteraction.InteractionMap interactions;
    
    @Override
    protected abstract MapCodec<? extends AbstractCauldronBlock> codec();
    
    public AbstractCauldronBlock(final Properties properties, final CauldronInteraction.InteractionMap interactions) {
        super(properties);
        this.interactions = interactions;
    }
    
    protected double getContentHeight(final BlockState state) {
        return 0.0;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final CauldronInteraction cauldronInteraction = this.interactions.map().get(stack.getItem());
        return cauldronInteraction.interact(state, level, pos, player, hand, stack, hitResult.getDirection());
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return AbstractCauldronBlock.SHAPE;
    }
    
    @Override
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return AbstractCauldronBlock.SHAPE_INSIDE;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    public abstract boolean isFull(final BlockState p0);
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockPos blockPos = PointedDripstoneBlock.findStalactiteTipAboveCauldron(level, pos);
        if (blockPos != null) {
            final Fluid cauldronFillFluidType = PointedDripstoneBlock.getCauldronFillFluidType(level, blockPos);
            if (cauldronFillFluidType != Fluids.EMPTY && this.canReceiveStalactiteDrip(cauldronFillFluidType)) {
                this.receiveStalactiteDrip(state, level, pos, cauldronFillFluidType);
            }
        }
    }
    
    protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
        return false;
    }
    
    protected void receiveStalactiteDrip(final BlockState state, final Level level, final BlockPos pos, final Fluid fluid) {
    }
    
    static {
        SHAPE_INSIDE = Block.column(12.0, 4.0, 16.0);
        SHAPE = Util.make(() -> {
            final int i = 4;
            final int i2 = 3;
            final int i3 = 2;
            return Shapes.join(Shapes.block(), Shapes.or(Block.column(16.0, 8.0, 0.0, 3.0), Block.column(8.0, 16.0, 0.0, 3.0), Block.column(12.0, 0.0, 3.0), AbstractCauldronBlock.SHAPE_INSIDE), BooleanOp.ONLY_FIRST);
        });
    }
}
