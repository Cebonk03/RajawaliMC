// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import java.util.Iterator;
import net.minecraft.tags.FluidTags;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SugarCaneBlock extends Block
{
    public static final MapCodec<SugarCaneBlock> CODEC;
    public static final IntegerProperty AGE;
    private static final VoxelShape SHAPE;
    
    public MapCodec<SugarCaneBlock> codec() {
        return SugarCaneBlock.CODEC;
    }
    
    protected SugarCaneBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SugarCaneBlock.AGE, 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SugarCaneBlock.SHAPE;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.isEmptyBlock(pos.above())) {
            int i;
            for (i = 1; level.getBlockState(pos.below(i)).is(this); ++i) {}
            if (i < level.paperConfig().maxGrowthHeight.reeds) {
                final int ageValue = state.getValue((Property<Integer>)SugarCaneBlock.AGE);
                final int modifier = level.spigotConfig.caneModifier;
                if (ageValue >= 15 || (modifier != 100 && random.nextFloat() < modifier / 1600.0f)) {
                    CraftEventFactory.handleBlockGrowEvent(level, pos.above(), this.defaultBlockState(), 3);
                    level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SugarCaneBlock.AGE, 0), 260);
                }
                else if (modifier == 100 || random.nextFloat() < modifier / 1600.0f) {
                    level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SugarCaneBlock.AGE, ageValue + 1), 260);
                }
            }
        }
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
        final BlockState blockState = level.getBlockState(pos.below());
        if (blockState.is(this)) {
            return true;
        }
        if (blockState.is(BlockTags.DIRT) || blockState.is(BlockTags.SAND)) {
            if (UniverseConfig.alwaysMoistSugarcane) {
                return true;
            }
            final BlockPos blockPos = pos.below();
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final BlockState blockState2 = level.getBlockState(blockPos.relative(direction));
                final FluidState fluidState = blockState2.getFluidState();
                if (fluidState.is(FluidTags.WATER) || blockState2.is(Blocks.FROSTED_ICE)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SugarCaneBlock.AGE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SugarCaneBlock::new);
        AGE = BlockStateProperties.AGE_15;
        SHAPE = Block.column(12.0, 0.0, 16.0);
    }
}
