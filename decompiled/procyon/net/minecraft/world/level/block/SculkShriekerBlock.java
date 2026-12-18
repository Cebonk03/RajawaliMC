// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class SculkShriekerBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<SculkShriekerBlock> CODEC;
    public static final BooleanProperty SHRIEKING;
    public static final BooleanProperty WATERLOGGED;
    public static final BooleanProperty CAN_SUMMON;
    private static final VoxelShape SHAPE_COLLISION;
    public static final double TOP_Y;
    
    public MapCodec<SculkShriekerBlock> codec() {
        return SculkShriekerBlock.CODEC;
    }
    
    public SculkShriekerBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SculkShriekerBlock.SHRIEKING, false)).setValue((Property<Comparable>)SculkShriekerBlock.WATERLOGGED, false)).setValue((Property<Comparable>)SculkShriekerBlock.CAN_SUMMON, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SculkShriekerBlock.SHRIEKING);
        builder.add(SculkShriekerBlock.WATERLOGGED);
        builder.add(SculkShriekerBlock.CAN_SUMMON);
    }
    
    @Override
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
        if (level instanceof final ServerLevel serverLevel) {
            final ServerPlayer serverPlayer = SculkShriekerBlockEntity.tryGetPlayer(entity);
            if (serverPlayer != null) {
                if (CraftEventFactory.callPlayerInteractEvent(serverPlayer, Action.PHYSICAL, pos, null, null, null, InteractSource.STEP_ON_SCULK_SHRIEKER).isCancelled()) {
                    return;
                }
                serverLevel.getBlockEntity(pos, BlockEntityType.SCULK_SHRIEKER).ifPresent(sculkShrieker -> sculkShrieker.tryShriek(serverLevel, serverPlayer));
            }
        }
        super.stepOn(level, pos, state, entity);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SculkShriekerBlock.SHRIEKING)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SculkShriekerBlock.SHRIEKING, false), 3);
            level.getBlockEntity(pos, BlockEntityType.SCULK_SHRIEKER).ifPresent(sculkShriekerBlockEntity -> sculkShriekerBlockEntity.tryRespond(level));
        }
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SculkShriekerBlock.SHAPE_COLLISION;
    }
    
    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return SculkShriekerBlock.SHAPE_COLLISION;
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SculkShriekerBlockEntity(pos, state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SculkShriekerBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)SculkShriekerBlock.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SculkShriekerBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
    }
    
    @Override
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        if (dropExperience) {
            return this.tryDropExperience(level, pos, stack, ConstantInt.of(5));
        }
        return 0;
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.SCULK_SHRIEKER, (level1, pos, state1, blockEntity) -> VibrationSystem.Ticker.tick(level1, blockEntity.getVibrationData(), blockEntity.getVibrationUser()));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SculkShriekerBlock::new);
        SHRIEKING = BlockStateProperties.SHRIEKING;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        CAN_SUMMON = BlockStateProperties.CAN_SUMMON;
        SHAPE_COLLISION = Block.column(16.0, 0.0, 8.0);
        TOP_Y = SculkShriekerBlock.SHAPE_COLLISION.max(Direction.Axis.Y);
    }
}
