// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class CactusBlock extends Block
{
    public static final MapCodec<CactusBlock> CODEC;
    public static final IntegerProperty AGE;
    public static final int MAX_AGE = 15;
    private static final VoxelShape SHAPE;
    private static final VoxelShape SHAPE_COLLISION;
    private static final int MAX_CACTUS_GROWING_HEIGHT = 3;
    private static final int ATTEMPT_GROW_CACTUS_FLOWER_AGE = 8;
    private static final double ATTEMPT_GROW_CACTUS_FLOWER_SMALL_CACTUS_CHANCE = 0.1;
    private static final double ATTEMPT_GROW_CACTUS_FLOWER_TALL_CACTUS_CHANCE = 0.25;
    
    public MapCodec<CactusBlock> codec() {
        return CactusBlock.CODEC;
    }
    
    protected CactusBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CactusBlock.AGE, 0));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockPos blockPos = pos.above();
        if (level.isEmptyBlock(blockPos)) {
            int i = 1;
            final int ageValue = state.getValue((Property<Integer>)CactusBlock.AGE);
            while (level.getBlockState(pos.below(i)).is(this)) {
                if (++i == level.paperConfig().maxGrowthHeight.cactus && ageValue == 15) {
                    return;
                }
            }
            if (!UniverseConfig.disableCactusFlowerGrow && ageValue == 8 && this.canSurvive(this.defaultBlockState(), level, pos.above())) {
                final double d = (i >= level.paperConfig().maxGrowthHeight.cactus) ? 0.25 : 0.1;
                if (random.nextDouble() <= d) {
                    CraftEventFactory.handleBlockGrowEvent(level, blockPos, Blocks.CACTUS_FLOWER.defaultBlockState(), 3);
                }
            }
            else if (ageValue == 15 && i < level.paperConfig().maxGrowthHeight.cactus) {
                if (!CraftEventFactory.handleBlockGrowEvent(level, blockPos, this.defaultBlockState(), 3)) {
                    return;
                }
                if (UniverseConfig.checkIfCactusCanSurviveBeforeGrowth && !this.canSurvive(level, blockPos)) {
                    level.levelEvent(2001, blockPos, Block.getId(state));
                    for (final ItemStack drop : Block.getDrops(state, level, pos, null)) {
                        Block.popResource(level, blockPos, drop);
                    }
                    level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CactusBlock.AGE, 0), 260);
                    return;
                }
                final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CactusBlock.AGE, 0);
                level.setBlock(pos, blockState, 260);
                level.neighborChanged(blockState, blockPos, this, null, false);
            }
            if (ageValue < 15) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CactusBlock.AGE, ageValue + 1), 260);
            }
        }
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CactusBlock.SHAPE_COLLISION;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CactusBlock.SHAPE;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return this.canSurvive(level, pos);
    }
    
    protected boolean canSurvive(final LevelReader level, final BlockPos pos) {
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockState blockState = level.getBlockState(pos.relative(direction));
            if (blockState.isSolid() || blockState.getFluidState().is(FluidTags.LAVA)) {
                return false;
            }
        }
        final BlockState blockState2 = level.getBlockState(pos.below());
        return (blockState2.is(Blocks.CACTUS) || blockState2.is(BlockTags.SAND)) && !level.getBlockState(pos.above()).liquid();
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        entity.hurt(level.damageSources().cactus().eventBlockDamager(level, pos), 1.0f);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CactusBlock.AGE);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CactusBlock::new);
        AGE = BlockStateProperties.AGE_15;
        SHAPE = Block.column(14.0, 0.0, 16.0);
        SHAPE_COLLISION = Block.column(14.0, 0.0, 15.0);
    }
}
