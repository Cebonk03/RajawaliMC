// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class HangingMossBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<HangingMossBlock> CODEC;
    private static final VoxelShape SHAPE_BASE;
    private static final VoxelShape SHAPE_TIP;
    public static final BooleanProperty TIP;
    
    public MapCodec<HangingMossBlock> codec() {
        return HangingMossBlock.CODEC;
    }
    
    public HangingMossBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)HangingMossBlock.TIP, true));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)HangingMossBlock.TIP) ? HangingMossBlock.SHAPE_TIP : HangingMossBlock.SHAPE_BASE;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(500) == 0) {
            final BlockState blockState = level.getBlockState(pos.above());
            if (blockState.is(BlockTags.PALE_OAK_LOGS) || blockState.is(Blocks.PALE_OAK_LEAVES)) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.PALE_HANGING_MOSS_IDLE, SoundSource.AMBIENT, 1.0f, 1.0f, false);
            }
        }
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return this.canStayAtPosition(level, pos);
    }
    
    private boolean canStayAtPosition(final BlockGetter level, final BlockPos pos) {
        final BlockPos blockPos = pos.relative(Direction.UP);
        final BlockState blockState = level.getBlockState(blockPos);
        return MultifaceBlock.canAttachTo(level, Direction.UP, blockPos, blockState) || blockState.is(Blocks.PALE_HANGING_MOSS);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!this.canStayAtPosition(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)HangingMossBlock.TIP, !level.getBlockState(pos.below()).is(this));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!this.canStayAtPosition(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HangingMossBlock.TIP);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return this.canGrowInto(level.getBlockState(this.getTip(level, pos).below()));
    }
    
    private boolean canGrowInto(final BlockState state) {
        return state.isAir();
    }
    
    public BlockPos getTip(final BlockGetter level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        BlockState blockState;
        do {
            mutableBlockPos.move(Direction.DOWN);
            blockState = level.getBlockState(mutableBlockPos);
        } while (blockState.is(this));
        return mutableBlockPos.relative(Direction.UP).immutable();
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockPos blockPos = this.getTip(level, pos).below();
        if (this.canGrowInto(level.getBlockState(blockPos))) {
            level.setBlockAndUpdate(blockPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)HangingMossBlock.TIP, true));
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(HangingMossBlock::new);
        SHAPE_BASE = Block.column(14.0, 0.0, 16.0);
        SHAPE_TIP = Block.column(14.0, 2.0, 16.0);
        TIP = BlockStateProperties.TIP;
    }
}
