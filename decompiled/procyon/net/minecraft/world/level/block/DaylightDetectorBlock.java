// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class DaylightDetectorBlock extends BaseEntityBlock
{
    public static final MapCodec<DaylightDetectorBlock> CODEC;
    public static final IntegerProperty POWER;
    public static final BooleanProperty INVERTED;
    private static final VoxelShape SHAPE;
    
    public MapCodec<DaylightDetectorBlock> codec() {
        return DaylightDetectorBlock.CODEC;
    }
    
    public DaylightDetectorBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)DaylightDetectorBlock.POWER, 0)).setValue((Property<Comparable>)DaylightDetectorBlock.INVERTED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return DaylightDetectorBlock.SHAPE;
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Integer>)DaylightDetectorBlock.POWER);
    }
    
    private static void updateSignalStrength(final BlockState state, final Level level, final BlockPos pos) {
        int i = level.getBrightness(LightLayer.SKY, pos) - level.getSkyDarken();
        float f = level.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, pos) * 0.017453292f;
        final boolean invertedValue = state.getValue((Property<Boolean>)DaylightDetectorBlock.INVERTED);
        if (invertedValue) {
            i = 15 - i;
        }
        else if (i > 0) {
            final float f2 = (f < 3.1415927f) ? 0.0f : 6.2831855f;
            f += (f2 - f) * 0.2f;
            i = Math.round(i * Mth.cos(f));
        }
        i = Mth.clamp(i, 0, 15);
        if (state.getValue((Property<Integer>)DaylightDetectorBlock.POWER) != i) {
            i = CraftEventFactory.callRedstoneChange(level, pos, state.getValue((Property<Integer>)DaylightDetectorBlock.POWER), i).getNewCurrent();
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DaylightDetectorBlock.POWER, i), 3);
        }
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.mayBuild()) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }
        if (!level.isClientSide()) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)DaylightDetectorBlock.INVERTED);
            level.setBlock(pos, blockState, 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, blockState));
            updateSignalStrength(blockState, level, pos);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new DaylightDetectorBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return (!level.isClientSide() && level.dimensionType().hasSkyLight()) ? BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.DAYLIGHT_DETECTOR, DaylightDetectorBlock::tickEntity) : null;
    }
    
    private static void tickEntity(final Level level, final BlockPos pos, final BlockState state, final DaylightDetectorBlockEntity blockEntity) {
        if (level.getGameTime() % 20L == 0L) {
            updateSignalStrength(state, level, pos);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DaylightDetectorBlock.POWER, DaylightDetectorBlock.INVERTED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DaylightDetectorBlock::new);
        POWER = BlockStateProperties.POWER;
        INVERTED = BlockStateProperties.INVERTED;
        SHAPE = Block.column(16.0, 0.0, 6.0);
    }
}
