// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.core.Vec3i;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.BooleanOp;
import java.util.Map;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class ButtonBlock extends FaceAttachedHorizontalDirectionalBlock
{
    public static final MapCodec<ButtonBlock> CODEC;
    public static final BooleanProperty POWERED;
    private final BlockSetType type;
    private final int ticksToStayPressed;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<ButtonBlock> codec() {
        return ButtonBlock.CODEC;
    }
    
    protected ButtonBlock(final BlockSetType type, final int ticksToStayPressed, final Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)ButtonBlock.POWERED, false)).setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.WALL));
        this.ticksToStayPressed = ticksToStayPressed;
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final VoxelShape voxelShape = Block.cube(14.0);
        final VoxelShape voxelShape2 = Block.cube(12.0);
        final Map<AttachFace, Map<Direction, VoxelShape>> map = Shapes.rotateAttachFace(Block.boxZ(6.0, 4.0, 8.0, 16.0));
        return this.getShapeForEachState(blockState -> Shapes.join((VoxelShape)map.get(blockState.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)).get(blockState.getValue(HorizontalDirectionalBlock.FACING)), ((boolean)blockState.getValue((Property<Boolean>)ButtonBlock.POWERED)) ? voxelShape : voxelShape1, BooleanOp.ONLY_FIRST));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)ButtonBlock.POWERED)) {
            return InteractionResult.CONSUME;
        }
        final boolean powered = state.getValue((Property<Boolean>)ButtonBlock.POWERED);
        final org.bukkit.block.Block block = CraftBlock.at(level, pos);
        final int old = powered ? 15 : 0;
        final int current = powered ? 0 : 15;
        final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, old, current);
        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
        if (eventRedstone.getNewCurrent() > 0 != !powered) {
            return InteractionResult.SUCCESS;
        }
        this.press(state, level, pos, player);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks() && !state.getValue((Property<Boolean>)ButtonBlock.POWERED)) {
            this.press(state, level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    public void press(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ButtonBlock.POWERED, true), 3);
        this.updateNeighbours(state, level, pos);
        level.scheduleTick(pos, this, this.ticksToStayPressed);
        this.playSound(player, level, pos, true);
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
    }
    
    protected void playSound(final Player player, final LevelAccessor level, final BlockPos pos, final boolean hitByArrow) {
        level.playSound(hitByArrow ? player : null, pos, this.getSound(hitByArrow), SoundSource.BLOCKS);
    }
    
    protected SoundEvent getSound(final boolean isOn) {
        return isOn ? this.type.buttonClickOn() : this.type.buttonClickOff();
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston && state.getValue((Property<Boolean>)ButtonBlock.POWERED)) {
            this.updateNeighbours(state, level, pos);
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Boolean>)ButtonBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (state.getValue((Property<Boolean>)ButtonBlock.POWERED) && FaceAttachedHorizontalDirectionalBlock.getConnectedDirection(state) == side) ? 15 : 0;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)ButtonBlock.POWERED)) {
            this.checkPressed(state, level, pos);
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (!level.isClientSide() && this.type.canButtonBeActivatedByArrows() && !state.getValue((Property<Boolean>)ButtonBlock.POWERED)) {
            this.checkPressed(state, level, pos);
        }
    }
    
    protected void checkPressed(final BlockState state, final Level level, final BlockPos pos) {
        final AbstractArrow abstractArrow = this.type.canButtonBeActivatedByArrows() ? level.getEntitiesOfClass(AbstractArrow.class, state.getShape(level, pos).bounds().move(pos)).stream().findFirst().orElse(null) : null;
        final boolean flag = abstractArrow != null;
        final boolean poweredValue = state.getValue((Property<Boolean>)ButtonBlock.POWERED);
        if (poweredValue != flag && flag) {
            final org.bukkit.block.Block block = CraftBlock.at(level, pos);
            final EntityInteractEvent event = new EntityInteractEvent(abstractArrow.getBukkitEntity(), block);
            level.getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
        }
        if (flag != poweredValue) {
            final boolean powered = poweredValue;
            final org.bukkit.block.Block block2 = CraftBlock.at(level, pos);
            final int old = powered ? 15 : 0;
            final int current = powered ? 0 : 15;
            final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block2, old, current);
            level.getCraftServer().getPluginManager().callEvent(eventRedstone);
            if ((flag && eventRedstone.getNewCurrent() <= 0) || (!flag && eventRedstone.getNewCurrent() > 0)) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ButtonBlock.POWERED, flag), 3);
            this.updateNeighbours(state, level, pos);
            this.playSound(null, level, pos, flag);
            level.gameEvent(abstractArrow, flag ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
        }
        if (flag) {
            level.scheduleTick(new BlockPos(pos), this, this.ticksToStayPressed);
        }
    }
    
    private void updateNeighbours(final BlockState state, final Level level, final BlockPos pos) {
        final Direction opposite = FaceAttachedHorizontalDirectionalBlock.getConnectedDirection(state).getOpposite();
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, opposite, opposite.getAxis().isHorizontal() ? Direction.UP : state.getValue(HorizontalDirectionalBlock.FACING));
        level.updateNeighborsAt(pos, this, orientation);
        level.updateNeighborsAt(pos.relative(opposite), this, orientation);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, ButtonBlock.POWERED, FaceAttachedHorizontalDirectionalBlock.FACE);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(buttonBlock -> buttonBlock.type), Codec.intRange(1, 1024).fieldOf("ticks_to_stay_pressed").forGetter(buttonBlock -> buttonBlock.ticksToStayPressed), BlockBehaviour.propertiesCodec()).apply(instance, ButtonBlock::new));
        POWERED = BlockStateProperties.POWERED;
    }
}
