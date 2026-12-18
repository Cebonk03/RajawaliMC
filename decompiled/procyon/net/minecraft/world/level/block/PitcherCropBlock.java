// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.server.level.ServerLevel;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class PitcherCropBlock extends DoublePlantBlock implements BonemealableBlock
{
    public static final MapCodec<PitcherCropBlock> CODEC;
    public static final int MAX_AGE = 4;
    public static final IntegerProperty AGE;
    public static final EnumProperty<DoubleBlockHalf> HALF;
    private static final int DOUBLE_PLANT_AGE_INTERSECTION = 3;
    private static final int BONEMEAL_INCREASE = 1;
    private static final VoxelShape SHAPE_BULB;
    private static final VoxelShape SHAPE_CROP;
    private final Function<BlockState, VoxelShape> shapes;
    
    @Override
    public MapCodec<PitcherCropBlock> codec() {
        return PitcherCropBlock.CODEC;
    }
    
    public PitcherCropBlock(final Properties properties) {
        super(properties);
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final int[] ints = { 0, 9, 11, 22, 26 };
        return this.getShapeForEachState(blockState -> {
            final int i = ((blockState.getValue((Property<Integer>)PitcherCropBlock.AGE) == 0) ? 4 : 6) + ints[blockState.getValue((Property<Integer>)PitcherCropBlock.AGE)];
            final int i2 = (blockState.getValue((Property<Integer>)PitcherCropBlock.AGE) == 0) ? 6 : 10;
            switch (blockState.getValue(PitcherCropBlock.HALF)) {
                default: {
                    throw new MatchException(null, null);
                }
                case LOWER: {
                    Block.column(i2, -1.0, Math.min(16, -1 + i));
                    break;
                }
                case UPPER: {
                    Block.column(i2, 0.0, Math.max(0, -1 + i - 16));
                    break;
                }
            }
            return;
        });
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.defaultBlockState();
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (state.getValue(PitcherCropBlock.HALF) == DoubleBlockHalf.LOWER) {
            return (state.getValue((Property<Integer>)PitcherCropBlock.AGE) == 0) ? PitcherCropBlock.SHAPE_BULB : PitcherCropBlock.SHAPE_CROP;
        }
        return Shapes.empty();
    }
    
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (isDouble(state.getValue((Property<Integer>)PitcherCropBlock.AGE))) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
    
    public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return (!isLower(state) || sufficientLight(level, pos)) && super.canSurvive(state, level, pos);
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PitcherCropBlock.AGE);
        super.createBlockStateDefinition(builder);
    }
    
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (level instanceof final ServerLevel serverLevel) {
            if (entity instanceof Ravager && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                serverLevel.destroyBlock(pos, true, entity);
            }
        }
    }
    
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return false;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
    }
    
    public boolean isRandomlyTicking(final BlockState state) {
        return state.getValue(PitcherCropBlock.HALF) == DoubleBlockHalf.LOWER && !this.isMaxAge(state);
    }
    
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final float growthSpeed = CropBlock.getGrowthSpeed(this, level, pos);
        final boolean flag = random.nextFloat() < level.spigotConfig.pitcherPlantModifier / (100.0 * (Math.floor(25.0f / growthSpeed) + 1.0));
        if (flag) {
            this.grow(level, state, pos, 1);
        }
    }
    
    private void grow(final ServerLevel level, final BlockState state, final BlockPos pos, final int ageIncrement) {
        final int min = Math.min(state.getValue((Property<Integer>)PitcherCropBlock.AGE) + ageIncrement, 4);
        if (this.canGrow(level, pos, state, min)) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PitcherCropBlock.AGE, min);
            if (!CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2)) {
                return;
            }
            if (isDouble(min)) {
                level.setBlock(pos.above(), ((StateHolder<O, BlockState>)blockState).setValue(PitcherCropBlock.HALF, DoubleBlockHalf.UPPER), 3);
            }
        }
    }
    
    private static boolean canGrowInto(final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.isAir() || blockState.is(Blocks.PITCHER_CROP);
    }
    
    private static boolean sufficientLight(final LevelReader level, final BlockPos pos) {
        return CropBlock.hasSufficientLight(level, pos);
    }
    
    private static boolean isLower(final BlockState state) {
        return state.is(Blocks.PITCHER_CROP) && state.getValue(PitcherCropBlock.HALF) == DoubleBlockHalf.LOWER;
    }
    
    private static boolean isDouble(final int age) {
        return age >= 3;
    }
    
    private boolean canGrow(final LevelReader level, final BlockPos pos, final BlockState state, final int age) {
        return !this.isMaxAge(state) && sufficientLight(level, pos) && (!isDouble(age) || canGrowInto(level, pos.above()));
    }
    
    private boolean isMaxAge(final BlockState state) {
        return state.getValue((Property<Integer>)PitcherCropBlock.AGE) >= 4;
    }
    
    private PosAndState getLowerHalf(final LevelReader level, final BlockPos pos, final BlockState state) {
        if (isLower(state)) {
            return new PosAndState(pos, state);
        }
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return isLower(blockState) ? new PosAndState(blockPos, blockState) : null;
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        final PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
        return lowerHalf != null && this.canGrow(level, lowerHalf.pos, lowerHalf.state, lowerHalf.state.getValue((Property<Integer>)PitcherCropBlock.AGE) + 1);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
        if (lowerHalf != null) {
            this.grow(level, lowerHalf.state, lowerHalf.pos, 1);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PitcherCropBlock::new);
        AGE = BlockStateProperties.AGE_4;
        HALF = DoublePlantBlock.HALF;
        SHAPE_BULB = Block.column(6.0, -1.0, 3.0);
        SHAPE_CROP = Block.column(10.0, -1.0, 5.0);
    }
    
    record PosAndState(BlockPos pos, BlockState state) {}
}
