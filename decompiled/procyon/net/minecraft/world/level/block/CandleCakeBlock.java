// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.List;
import com.google.common.collect.Maps;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class CandleCakeBlock extends AbstractCandleBlock
{
    public static final MapCodec<CandleCakeBlock> CODEC;
    public static final BooleanProperty LIT;
    private static final VoxelShape SHAPE;
    private static final Map<CandleBlock, CandleCakeBlock> BY_CANDLE;
    private static final Iterable<Vec3> PARTICLE_OFFSETS;
    private final CandleBlock candleBlock;
    
    public MapCodec<CandleCakeBlock> codec() {
        return CandleCakeBlock.CODEC;
    }
    
    protected CandleCakeBlock(final Block candleBlock, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CandleCakeBlock.LIT, false));
        if (candleBlock instanceof final CandleBlock candleBlock2) {
            CandleCakeBlock.BY_CANDLE.put(candleBlock2, this);
            this.candleBlock = candleBlock2;
            return;
        }
        throw new IllegalArgumentException("Expected block to be of " + String.valueOf(CandleBlock.class) + " was " + String.valueOf(candleBlock.getClass()));
    }
    
    @Override
    protected Iterable<Vec3> getParticleOffsets(final BlockState state) {
        return CandleCakeBlock.PARTICLE_OFFSETS;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CandleCakeBlock.SHAPE;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            return InteractionResult.PASS;
        }
        if (candleHit(hitResult) && stack.isEmpty() && state.getValue((Property<Boolean>)CandleCakeBlock.LIT)) {
            AbstractCandleBlock.extinguish(player, state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final InteractionResult interactionResult = CakeBlock.eat(level, pos, Blocks.CAKE.defaultBlockState(), player);
        if (interactionResult.consumesAction()) {
            Block.dropResources(state, level, pos);
        }
        return interactionResult;
    }
    
    private static boolean candleHit(final BlockHitResult hit) {
        return hit.getLocation().y - hit.getBlockPos().getY() > 0.5;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CandleCakeBlock.LIT);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Blocks.CAKE);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.DOWN && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return CakeBlock.FULL_CAKE_SIGNAL;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    public static BlockState byCandle(final CandleBlock candle) {
        return CandleCakeBlock.BY_CANDLE.get(candle).defaultBlockState();
    }
    
    public static boolean canLight(final BlockState state) {
        return state.is(BlockTags.CANDLE_CAKES, blockStateBase -> blockStateBase.hasProperty(CandleCakeBlock.LIT) && !state.getValue((Property<Boolean>)CandleCakeBlock.LIT));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("candle").forGetter(candleCakeBlock -> candleCakeBlock.candleBlock), BlockBehaviour.propertiesCodec()).apply(instance, CandleCakeBlock::new));
        LIT = AbstractCandleBlock.LIT;
        SHAPE = Shapes.or(Block.column(2.0, 8.0, 14.0), Block.column(14.0, 0.0, 8.0));
        BY_CANDLE = Maps.newHashMap();
        PARTICLE_OFFSETS = List.of(new Vec3(8.0, 16.0, 8.0).scale(0.0625));
    }
}
