// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import java.util.Collection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class SculkVeinBlock extends MultifaceSpreadeableBlock implements SculkBehaviour
{
    public static final MapCodec<SculkVeinBlock> CODEC;
    private final MultifaceSpreader veinSpreader;
    private final MultifaceSpreader sameSpaceSpreader;
    
    @Override
    public MapCodec<SculkVeinBlock> codec() {
        return SculkVeinBlock.CODEC;
    }
    
    public SculkVeinBlock(final Properties properties) {
        super(properties);
        this.veinSpreader = new MultifaceSpreader(new SculkVeinSpreaderConfig(MultifaceSpreader.DEFAULT_SPREAD_ORDER));
        this.sameSpaceSpreader = new MultifaceSpreader(new SculkVeinSpreaderConfig(new MultifaceSpreader.SpreadType[] { MultifaceSpreader.SpreadType.SAME_POSITION }));
    }
    
    @Override
    public MultifaceSpreader getSpreader() {
        return this.veinSpreader;
    }
    
    public MultifaceSpreader getSameSpaceSpreader() {
        return this.sameSpaceSpreader;
    }
    
    public static boolean regrow(final LevelAccessor level, final BlockPos pos, final BlockState state, final Collection<Direction> directions) {
        boolean flag = false;
        BlockState blockState = Blocks.SCULK_VEIN.defaultBlockState();
        for (final Direction direction : directions) {
            if (MultifaceBlock.canAttachTo(level, pos, direction)) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)MultifaceBlock.getFaceProperty(direction), true);
                flag = true;
            }
        }
        if (!flag) {
            return false;
        }
        if (!state.getFluidState().isEmpty()) {
            blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)MultifaceBlock.WATERLOGGED, true);
        }
        level.setBlock(pos, blockState, 3);
        return true;
    }
    
    @Override
    public void onDischarged(final LevelAccessor level, BlockState state, final BlockPos pos, final RandomSource random) {
        if (state.is(this)) {
            for (final Direction direction : MultifaceBlock.DIRECTIONS) {
                final BooleanProperty faceProperty = MultifaceBlock.getFaceProperty(direction);
                if (state.getValue((Property<Boolean>)faceProperty) && level.getBlockState(pos.relative(direction)).is(Blocks.SCULK)) {
                    state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)faceProperty, false);
                }
            }
            if (!MultifaceBlock.hasAnyFace(state)) {
                final FluidState fluidState = level.getFluidState(pos);
                state = (fluidState.isEmpty() ? Blocks.AIR : Blocks.WATER).defaultBlockState();
            }
            level.setBlock(pos, state, 3);
            super.onDischarged(level, state, pos, random);
        }
    }
    
    @Override
    public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader, final boolean shouldConvertBlocks) {
        if (shouldConvertBlocks && this.attemptPlaceSculk(spreader, level, cursor.getPos(), random, pos)) {
            return cursor.getCharge() - 1;
        }
        return (random.nextInt(spreader.chargeDecayRate()) == 0) ? Mth.floor(cursor.getCharge() * 0.5f) : cursor.getCharge();
    }
    
    private boolean attemptPlaceSculk(final SculkSpreader spreader, final LevelAccessor level, final BlockPos pos, final RandomSource random, final BlockPos sourceBlock) {
        final BlockState blockState = level.getBlockState(pos);
        final TagKey<Block> tagKey = spreader.replaceableBlocks();
        for (final Direction direction : Direction.allShuffled(random)) {
            if (MultifaceBlock.hasFace(blockState, direction)) {
                final BlockPos blockPos = pos.relative(direction);
                final BlockState blockState2 = level.getBlockState(blockPos);
                if (!blockState2.is(tagKey)) {
                    continue;
                }
                final BlockState blockState3 = Blocks.SCULK.defaultBlockState();
                if (!CraftEventFactory.handleBlockSpreadEvent(level, sourceBlock, blockPos, blockState3, 3)) {
                    return false;
                }
                Block.pushEntitiesUp(blockState2, blockState3, level, blockPos);
                level.playSound(null, blockPos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0f, 1.0f);
                this.veinSpreader.spreadAll(blockState3, level, blockPos, spreader.isWorldGeneration());
                final Direction opposite = direction.getOpposite();
                for (final Direction direction2 : MultifaceBlock.DIRECTIONS) {
                    if (direction2 != opposite) {
                        final BlockPos blockPos2 = blockPos.relative(direction2);
                        final BlockState blockState4 = level.getBlockState(blockPos2);
                        if (blockState4.is(this)) {
                            this.onDischarged(level, blockState4, blockPos2, random);
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }
    
    public static boolean hasSubstrateAccess(final LevelAccessor level, final BlockState state, final BlockPos pos) {
        if (!state.is(Blocks.SCULK_VEIN)) {
            return false;
        }
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (MultifaceBlock.hasFace(state, direction) && level.getBlockState(pos.relative(direction)).is(BlockTags.SCULK_REPLACEABLE)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SculkVeinBlock::new);
    }
    
    class SculkVeinSpreaderConfig extends MultifaceSpreader.DefaultSpreaderConfig
    {
        private final MultifaceSpreader.SpreadType[] spreadTypes;
        
        public SculkVeinSpreaderConfig(final SculkVeinBlock this$0, final MultifaceSpreader.SpreadType... spreadTypes) {
            super(this$0);
            this.spreadTypes = spreadTypes;
        }
        
        public boolean stateCanBeReplaced(final BlockGetter level, final BlockPos pos, final BlockPos spreadPos, final Direction direction, final BlockState state) {
            final BlockState blockState = level.getBlockState(spreadPos.relative(direction));
            if (!blockState.is(Blocks.SCULK) && !blockState.is(Blocks.SCULK_CATALYST) && !blockState.is(Blocks.MOVING_PISTON)) {
                if (pos.distManhattan(spreadPos) == 2) {
                    final BlockPos blockPos = pos.relative(direction.getOpposite());
                    if (level.getBlockState(blockPos).isFaceSturdy(level, blockPos, direction)) {
                        return false;
                    }
                }
                final FluidState fluidState = state.getFluidState();
                return (fluidState.isEmpty() || fluidState.is(Fluids.WATER)) && !state.is(BlockTags.FIRE) && (state.canBeReplaced() || super.stateCanBeReplaced(level, pos, spreadPos, direction, state));
            }
            return false;
        }
        
        @Override
        public MultifaceSpreader.SpreadType[] getSpreadTypes() {
            return this.spreadTypes;
        }
        
        @Override
        public boolean isOtherBlockValidAsSource(final BlockState otherBlock) {
            return !otherBlock.is(Blocks.SCULK_VEIN);
        }
    }
}
