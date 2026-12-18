// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import java.util.Map;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class LeverBlock extends FaceAttachedHorizontalDirectionalBlock
{
    public static final MapCodec<LeverBlock> CODEC;
    public static final BooleanProperty POWERED;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<LeverBlock> codec() {
        return LeverBlock.CODEC;
    }
    
    protected LeverBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)LeverBlock.POWERED, false)).setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.WALL));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final Map<AttachFace, Map<Direction, VoxelShape>> map = Shapes.rotateAttachFace(Block.boxZ(6.0, 8.0, 10.0, 16.0));
        return this.getShapeForEachState(blockState -> map.get(blockState.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)).get(blockState.getValue(HorizontalDirectionalBlock.FACING)), (Property<?>[])new Property[] { LeverBlock.POWERED });
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (level.isClientSide()) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)LeverBlock.POWERED);
            if (blockState.getValue((Property<Boolean>)LeverBlock.POWERED)) {
                makeParticle(blockState, level, pos, 1.0f);
            }
        }
        else {
            final boolean powered = state.getValue((Property<Boolean>)LeverBlock.POWERED);
            final org.bukkit.block.Block block = CraftBlock.at(level, pos);
            final int old = powered ? 15 : 0;
            final int current = powered ? 0 : 15;
            final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, old, current);
            level.getCraftServer().getPluginManager().callEvent(eventRedstone);
            if (eventRedstone.getNewCurrent() > 0 != !powered) {
                return InteractionResult.SUCCESS;
            }
            this.pull(state, level, pos, null);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks()) {
            this.pull(state, level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    public void pull(BlockState state, final Level level, final BlockPos pos, final Player player) {
        state = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)LeverBlock.POWERED);
        level.setBlock(pos, state, 3);
        this.updateNeighbours(state, level, pos);
        playSound(player, level, pos, state);
        level.gameEvent(player, state.getValue((Property<Boolean>)LeverBlock.POWERED) ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
    }
    
    protected static void playSound(final Player player, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        final float f = state.getValue((Property<Boolean>)LeverBlock.POWERED) ? 0.6f : 0.5f;
        level.playSound(player, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3f, f);
    }
    
    private static void makeParticle(final BlockState state, final LevelAccessor level, final BlockPos pos, final float alpha) {
        final Direction opposite = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        final Direction opposite2 = FaceAttachedHorizontalDirectionalBlock.getConnectedDirection(state).getOpposite();
        final double d = pos.getX() + 0.5 + 0.1 * opposite.getStepX() + 0.2 * opposite2.getStepX();
        final double d2 = pos.getY() + 0.5 + 0.1 * opposite.getStepY() + 0.2 * opposite2.getStepY();
        final double d3 = pos.getZ() + 0.5 + 0.1 * opposite.getStepZ() + 0.2 * opposite2.getStepZ();
        level.addParticle(new DustParticleOptions(16711680, alpha), d, d2, d3, 0.0, 0.0, 0.0);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)LeverBlock.POWERED) && random.nextFloat() < 0.25f) {
            makeParticle(state, level, pos, 0.5f);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston && state.getValue((Property<Boolean>)LeverBlock.POWERED)) {
            this.updateNeighbours(state, level, pos);
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Boolean>)LeverBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (state.getValue((Property<Boolean>)LeverBlock.POWERED) && FaceAttachedHorizontalDirectionalBlock.getConnectedDirection(state) == side) ? 15 : 0;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    private void updateNeighbours(final BlockState state, final Level level, final BlockPos pos) {
        final Direction opposite = FaceAttachedHorizontalDirectionalBlock.getConnectedDirection(state).getOpposite();
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, opposite, opposite.getAxis().isHorizontal() ? Direction.UP : state.getValue(HorizontalDirectionalBlock.FACING));
        level.updateNeighborsAt(pos, this, orientation);
        level.updateNeighborsAt(pos.relative(opposite), this, orientation);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FaceAttachedHorizontalDirectionalBlock.FACE, HorizontalDirectionalBlock.FACING, LeverBlock.POWERED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LeverBlock::new);
        POWERED = BlockStateProperties.POWERED;
    }
}
