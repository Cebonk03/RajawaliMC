// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class CreakingHeartBlock extends BaseEntityBlock
{
    public static final MapCodec<CreakingHeartBlock> CODEC;
    public static final EnumProperty<Direction.Axis> AXIS;
    public static final EnumProperty<CreakingHeartState> STATE;
    public static final BooleanProperty NATURAL;
    
    public MapCodec<CreakingHeartBlock> codec() {
        return CreakingHeartBlock.CODEC;
    }
    
    protected CreakingHeartBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CreakingHeartBlock.AXIS, Direction.Axis.Y)).setValue(CreakingHeartBlock.STATE, CreakingHeartState.UPROOTED)).setValue((Property<Comparable>)CreakingHeartBlock.NATURAL, false));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new CreakingHeartBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) {
            return null;
        }
        return (state.getValue(CreakingHeartBlock.STATE) != CreakingHeartState.UPROOTED) ? BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.CREAKING_HEART, CreakingHeartBlockEntity::serverTick) : null;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos) && state.getValue(CreakingHeartBlock.STATE) != CreakingHeartState.UPROOTED && random.nextInt(16) == 0 && isSurroundedByLogs(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.CREAKING_HEART_IDLE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        scheduledTickAccess.scheduleTick(pos, this, 1);
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockState blockState = updateState(state, level, pos);
        if (blockState != state) {
            level.setBlock(pos, blockState, 3);
        }
    }
    
    private static BlockState updateState(final BlockState state, final Level level, final BlockPos pos) {
        final boolean hasRequiredLogs = hasRequiredLogs(state, level, pos);
        final boolean flag = state.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED;
        return (hasRequiredLogs && flag) ? ((StateHolder<O, BlockState>)state).setValue(CreakingHeartBlock.STATE, level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT) : state;
    }
    
    public static boolean hasRequiredLogs(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction.Axis axis = state.getValue(CreakingHeartBlock.AXIS);
        for (final Direction direction : axis.getDirections()) {
            final BlockState blockState = level.getBlockState(pos.relative(direction));
            if (!blockState.is(BlockTags.PALE_OAK_LOGS) || blockState.getValue(CreakingHeartBlock.AXIS) != axis) {
                return false;
            }
        }
        return true;
    }
    
    private static boolean isSurroundedByLogs(final LevelAccessor level, final BlockPos pos) {
        for (final Direction direction : Direction.VALUES) {
            final BlockPos blockPos = pos.relative(direction);
            final BlockState blockState = level.getBlockState(blockPos);
            if (!blockState.is(BlockTags.PALE_OAK_LOGS)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return updateState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CreakingHeartBlock.AXIS, context.getClickedFace().getAxis()), context.getLevel(), context.getClickedPos());
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CreakingHeartBlock.AXIS, CreakingHeartBlock.STATE, CreakingHeartBlock.NATURAL);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CreakingHeartBlockEntity creakingHeartBlockEntity) {
            if (explosion instanceof final ServerExplosion serverExplosion) {
                if (explosion.getBlockInteraction().shouldAffectBlocklikeEntities()) {
                    creakingHeartBlockEntity.removeProtector(serverExplosion.getDamageSource());
                    final LivingEntity indirectSourceEntity = explosion.getIndirectSourceEntity();
                    if (indirectSourceEntity instanceof final Player player) {
                        if (explosion.getBlockInteraction().shouldAffectBlocklikeEntities()) {
                            this.tryAwardExperience(player, state, level, pos);
                        }
                    }
                }
            }
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CreakingHeartBlockEntity creakingHeartBlockEntity) {
            creakingHeartBlockEntity.removeProtector(player.damageSources().playerAttack(player));
            this.tryAwardExperience(player, state, level, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    private void tryAwardExperience(final Player player, final BlockState state, final Level level, final BlockPos pos) {
        if (!player.preventsBlockDrops() && !player.isSpectator() && state.getValue((Property<Boolean>)CreakingHeartBlock.NATURAL) && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            this.popExperience(serverLevel, pos, level.random.nextIntBetweenInclusive(20, 24));
        }
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (state.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED) {
            return 0;
        }
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        int analogOutputSignal;
        if (blockEntity instanceof final CreakingHeartBlockEntity creakingHeartBlockEntity) {
            analogOutputSignal = creakingHeartBlockEntity.getAnalogOutputSignal();
        }
        else {
            analogOutputSignal = 0;
        }
        return analogOutputSignal;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CreakingHeartBlock::new);
        AXIS = BlockStateProperties.AXIS;
        STATE = BlockStateProperties.CREAKING_HEART_STATE;
        NATURAL = BlockStateProperties.NATURAL;
    }
}
