// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class BubbleColumnBlock extends Block implements BucketPickup
{
    public static final MapCodec<BubbleColumnBlock> CODEC;
    public static final BooleanProperty DRAG_DOWN;
    private static final int CHECK_PERIOD = 5;
    
    public MapCodec<BubbleColumnBlock> codec() {
        return BubbleColumnBlock.CODEC;
    }
    
    public BubbleColumnBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)BubbleColumnBlock.DRAG_DOWN, true));
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (pastEdges) {
            final BlockState blockState = level.getBlockState(pos.above());
            final boolean flag = blockState.getCollisionShape(level, pos).isEmpty() && blockState.getFluidState().isEmpty();
            if (flag) {
                entity.onAboveBubbleColumn(state.getValue((Property<Boolean>)BubbleColumnBlock.DRAG_DOWN), pos);
            }
            else {
                entity.onInsideBubbleColumn(state.getValue((Property<Boolean>)BubbleColumnBlock.DRAG_DOWN));
            }
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        updateColumn(level, pos, state, level.getBlockState(pos.below()));
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource(false);
    }
    
    public static void updateColumn(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        updateColumn(level, pos, level.getBlockState(pos), state);
    }
    
    public static void updateColumn(final LevelAccessor level, final BlockPos pos, final BlockState fluid, final BlockState state) {
        if (canExistIn(fluid)) {
            final BlockState columnState = getColumnState(state);
            level.setBlock(pos, columnState, 2);
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.UP);
            while (canExistIn(level.getBlockState(mutableBlockPos))) {
                if (!level.setBlock(mutableBlockPos, columnState, 2)) {
                    return;
                }
                mutableBlockPos.move(Direction.UP);
            }
        }
    }
    
    private static boolean canExistIn(final BlockState state) {
        return state.is(Blocks.BUBBLE_COLUMN) || (state.is(Blocks.WATER) && state.getFluidState().getAmount() >= 8 && state.getFluidState().isSource());
    }
    
    private static BlockState getColumnState(final BlockState state) {
        if (state.is(Blocks.BUBBLE_COLUMN)) {
            return state;
        }
        if (state.is(Blocks.SOUL_SAND)) {
            return ((StateHolder<O, BlockState>)Blocks.BUBBLE_COLUMN.defaultBlockState()).setValue((Property<Comparable>)BubbleColumnBlock.DRAG_DOWN, false);
        }
        return state.is(Blocks.MAGMA_BLOCK) ? ((StateHolder<O, BlockState>)Blocks.BUBBLE_COLUMN.defaultBlockState()).setValue((Property<Comparable>)BubbleColumnBlock.DRAG_DOWN, true) : Blocks.WATER.defaultBlockState();
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final double d = pos.getX();
        final double d2 = pos.getY();
        final double d3 = pos.getZ();
        if (state.getValue((Property<Boolean>)BubbleColumnBlock.DRAG_DOWN)) {
            level.addAlwaysVisibleParticle(ParticleTypes.CURRENT_DOWN, d + 0.5, d2 + 0.8, d3, 0.0, 0.0, 0.0);
            if (random.nextInt(200) == 0) {
                level.playLocalSound(d, d2, d3, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f, false);
            }
        }
        else {
            level.addAlwaysVisibleParticle(ParticleTypes.BUBBLE_COLUMN_UP, d + 0.5, d2, d3 + 0.5, 0.0, 0.04, 0.0);
            level.addAlwaysVisibleParticle(ParticleTypes.BUBBLE_COLUMN_UP, d + random.nextFloat(), d2 + random.nextFloat(), d3 + random.nextFloat(), 0.0, 0.04, 0.0);
            if (random.nextInt(200) == 0) {
                level.playLocalSound(d, d2, d3, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f, false);
            }
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (!state.canSurvive(level, pos) || direction == Direction.DOWN || (direction == Direction.UP && !neighborState.is(Blocks.BUBBLE_COLUMN) && canExistIn(neighborState))) {
            scheduledTickAccess.scheduleTick(pos, this, 5);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.below());
        return blockState.is(Blocks.BUBBLE_COLUMN) || blockState.is(Blocks.MAGMA_BLOCK) || blockState.is(Blocks.SOUL_SAND);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BubbleColumnBlock.DRAG_DOWN);
    }
    
    @Override
    public ItemStack pickupBlock(final LivingEntity owner, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        return new ItemStack(Items.WATER_BUCKET);
    }
    
    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Fluids.WATER.getPickupSound();
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BubbleColumnBlock::new);
        DRAG_DOWN = BlockStateProperties.DRAG;
    }
}
