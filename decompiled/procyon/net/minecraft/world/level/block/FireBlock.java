// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.Collector;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.block.TNTPrimeEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Vec3i;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockFadeEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import java.util.Iterator;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.Property;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.level.block.state.BlockBehaviour;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class FireBlock extends BaseFireBlock
{
    public static final MapCodec<FireBlock> CODEC;
    public static final int MAX_AGE = 15;
    public static final IntegerProperty AGE;
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final BooleanProperty UP;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    private final Function<BlockState, VoxelShape> shapes;
    private static final int IGNITE_INSTANT = 60;
    private static final int IGNITE_EASY = 30;
    private static final int IGNITE_MEDIUM = 15;
    private static final int IGNITE_HARD = 5;
    private static final int BURN_INSTANT = 100;
    private static final int BURN_EASY = 60;
    private static final int BURN_MEDIUM = 20;
    private static final int BURN_HARD = 5;
    public final Object2IntMap<Block> igniteOdds;
    private final Object2IntMap<Block> burnOdds;
    
    public MapCodec<FireBlock> codec() {
        return FireBlock.CODEC;
    }
    
    public FireBlock(final Properties properties) {
        super(properties, 1.0f);
        this.igniteOdds = new Object2IntOpenHashMap<Block>();
        this.burnOdds = new Object2IntOpenHashMap<Block>();
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)FireBlock.AGE, 0)).setValue((Property<Comparable>)FireBlock.NORTH, false)).setValue((Property<Comparable>)FireBlock.EAST, false)).setValue((Property<Comparable>)FireBlock.SOUTH, false)).setValue((Property<Comparable>)FireBlock.WEST, false)).setValue((Property<Comparable>)FireBlock.UP, false));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final Map<Direction, VoxelShape> map = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape = Shapes.empty();
            FireBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, BooleanProperty> entry = iterator.next();
                if (blockState.getValue((Property<Boolean>)entry.getValue())) {
                    voxelShape = Shapes.or(voxelShape, map.get(entry.getKey()));
                }
            }
            return voxelShape.isEmpty() ? BaseFireBlock.SHAPE : voxelShape;
        }, (Property<?>[])new Property[] { FireBlock.AGE });
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!(level instanceof ServerLevel)) {
            return this.canSurvive(state, level, pos) ? this.getStateWithAge(level, pos, state.getValue((Property<Integer>)FireBlock.AGE)) : Blocks.AIR.defaultBlockState();
        }
        if (!this.canSurvive(state, level, pos)) {
            if (!(level instanceof Level)) {
                return Blocks.AIR.defaultBlockState();
            }
            final Level world1 = (Level)level;
            final CraftBlockState blockState = CraftBlockStates.getBlockState(world1, pos);
            blockState.setData(Blocks.AIR.defaultBlockState());
            final BlockFadeEvent event = new BlockFadeEvent(blockState.getBlock(), blockState);
            world1.getCraftServer().getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                return blockState.getHandle();
            }
        }
        return this.getStateWithAge(level, pos, state.getValue((Property<Integer>)FireBlock.AGE));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.getStateForPlacement(context.getLevel(), context.getClickedPos());
    }
    
    protected BlockState getStateForPlacement(final BlockGetter level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        if (!this.canBurn(blockState) && !blockState.isFaceSturdy(level, blockPos, Direction.UP)) {
            BlockState blockState2 = this.defaultBlockState();
            for (final Direction direction : Direction.VALUES) {
                final BooleanProperty booleanProperty = FireBlock.PROPERTY_BY_DIRECTION.get(direction);
                if (booleanProperty != null) {
                    blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)booleanProperty, this.canBurn(level.getBlockState(pos.relative(direction))));
                }
            }
            return blockState2;
        }
        return this.defaultBlockState();
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP) || this.isValidFireLocation(level, pos);
    }
    
    @Override
    protected void tick(BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        level.scheduleTick(pos, this, getFireTickDelay(level));
        if (level.canSpreadFireAround(pos)) {
            if (!state.canSurvive(level, pos)) {
                this.fireExtinguished(level, pos);
            }
            final BlockState blockState = level.getBlockState(pos.below());
            final boolean isTag = blockState.is(level.dimensionType().infiniburn());
            final int ageValue = state.getValue((Property<Integer>)FireBlock.AGE);
            if (!isTag && level.isRaining() && this.isNearRain(level, pos) && random.nextFloat() < 0.2f + ageValue * 0.03f) {
                this.fireExtinguished(level, pos);
            }
            else {
                final int min = Math.min(15, ageValue + random.nextInt(3) / 2);
                if (ageValue != min) {
                    state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FireBlock.AGE, min);
                    level.setBlock(pos, state, 260);
                }
                if (!isTag) {
                    if (!this.isValidFireLocation(level, pos)) {
                        final BlockPos blockPos = pos.below();
                        if (!level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP) || ageValue > 3) {
                            this.fireExtinguished(level, pos);
                        }
                        return;
                    }
                    if (ageValue == 15 && random.nextInt(4) == 0 && !this.canBurn(level.getBlockState(pos.below()))) {
                        this.fireExtinguished(level, pos);
                        return;
                    }
                }
                final boolean value = level.environmentAttributes().getValue(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, pos);
                final int i = value ? -50 : 0;
                this.checkBurnOut(level, pos.east(), 300 + i, random, ageValue, pos);
                this.checkBurnOut(level, pos.west(), 300 + i, random, ageValue, pos);
                this.checkBurnOut(level, pos.below(), 250 + i, random, ageValue, pos);
                this.checkBurnOut(level, pos.above(), 250 + i, random, ageValue, pos);
                this.checkBurnOut(level, pos.north(), 300 + i, random, ageValue, pos);
                this.checkBurnOut(level, pos.south(), 300 + i, random, ageValue, pos);
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for (int i2 = -1; i2 <= 1; ++i2) {
                    for (int i3 = -1; i3 <= 1; ++i3) {
                        for (int i4 = -1; i4 <= 4; ++i4) {
                            if (i2 != 0 || i4 != 0 || i3 != 0) {
                                int i5 = 100;
                                if (i4 > 1) {
                                    i5 += (i4 - 1) * 100;
                                }
                                mutableBlockPos.setWithOffset(pos, i2, i4, i3);
                                final int igniteOdds = this.getIgniteOdds(level, mutableBlockPos);
                                if (igniteOdds > 0) {
                                    int i6 = (igniteOdds + 40 + level.getDifficulty().getId() * 7) / (ageValue + 30);
                                    if (value) {
                                        i6 /= 2;
                                    }
                                    if (i6 > 0 && random.nextInt(i5) <= i6 && (!level.isRaining() || !this.isNearRain(level, mutableBlockPos))) {
                                        final int min2 = Math.min(15, ageValue + random.nextInt(5) / 4);
                                        if (!level.getBlockState(mutableBlockPos).is(Blocks.FIRE)) {
                                            if (!CraftEventFactory.callBlockIgniteEvent(level, mutableBlockPos, pos).isCancelled()) {
                                                CraftEventFactory.handleBlockSpreadEvent(level, pos, mutableBlockPos, this.getStateWithAge(level, mutableBlockPos, min2), 3);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    protected boolean isNearRain(final Level level, final BlockPos pos) {
        return level.isRainingAt(pos) || level.isRainingAt(pos.west()) || level.isRainingAt(pos.east()) || level.isRainingAt(pos.north()) || level.isRainingAt(pos.south());
    }
    
    private int getBurnOdds(final BlockState state) {
        return (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue((Property<Boolean>)BlockStateProperties.WATERLOGGED)) ? 0 : this.burnOdds.getInt(state.getBlock());
    }
    
    private int getIgniteOdds(final BlockState state) {
        return (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue((Property<Boolean>)BlockStateProperties.WATERLOGGED)) ? 0 : this.igniteOdds.getInt(state.getBlock());
    }
    
    private void checkBurnOut(final Level level, final BlockPos pos, final int chance, final RandomSource random, final int age, final BlockPos sourcePos) {
        final int burnOdds = this.getBurnOdds(level.getBlockState(pos));
        if (random.nextInt(chance) < burnOdds) {
            final BlockState blockState = level.getBlockState(pos);
            final org.bukkit.block.Block burnBlock = CraftBlock.at(level, pos);
            final org.bukkit.block.Block sourceBlock = CraftBlock.at(level, sourcePos);
            final BlockBurnEvent event = new BlockBurnEvent(burnBlock, sourceBlock);
            if (!event.callEvent()) {
                return;
            }
            if (blockState.getBlock() instanceof TntBlock && !CraftEventFactory.callTNTPrimeEvent(level, pos, TNTPrimeEvent.PrimeCause.FIRE, null, sourcePos)) {
                return;
            }
            if (random.nextInt(age + 10) < 5 && !level.isRainingAt(pos)) {
                final int min = Math.min(age + random.nextInt(5) / 4, 15);
                level.setBlock(pos, this.getStateWithAge(level, pos, min), 3);
            }
            else if (!blockState.is(Blocks.TNT)) {
                level.removeBlock(pos, false);
            }
            final Block block = blockState.getBlock();
            if (block instanceof TntBlock) {
                final org.bukkit.block.Block tntBlock = CraftBlock.at(level, pos);
                if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                    return;
                }
                level.removeBlock(pos, false);
                TntBlock.prime(level, pos);
            }
        }
    }
    
    private BlockState getStateWithAge(final LevelReader level, final BlockPos pos, final int age) {
        final BlockState state = BaseFireBlock.getState(level, pos);
        return state.is(Blocks.FIRE) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FireBlock.AGE, age) : state;
    }
    
    private boolean isValidFireLocation(final BlockGetter level, final BlockPos pos) {
        for (final Direction direction : Direction.VALUES) {
            if (this.canBurn(level.getBlockState(pos.relative(direction)))) {
                return true;
            }
        }
        return false;
    }
    
    private int getIgniteOdds(final LevelReader level, final BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return 0;
        }
        int i = 0;
        for (final Direction direction : Direction.VALUES) {
            final BlockState blockState = level.getBlockState(pos.relative(direction));
            i = Math.max(this.getIgniteOdds(blockState), i);
        }
        return i;
    }
    
    @Override
    protected boolean canBurn(final BlockState state) {
        return this.getIgniteOdds(state) > 0;
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, final UseOnContext context) {
        super.onPlace(state, level, pos, oldState, movedByPiston, context);
        level.scheduleTick(pos, this, getFireTickDelay(level));
    }
    
    private static int getFireTickDelay(final Level level) {
        return level.paperConfig().environment.fireTickDelay + level.random.nextInt(10);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FireBlock.AGE, FireBlock.NORTH, FireBlock.EAST, FireBlock.SOUTH, FireBlock.WEST, FireBlock.UP);
    }
    
    public void setFlammable(final Block block, final int encouragement, final int flammability) {
        this.igniteOdds.put(block, encouragement);
        this.burnOdds.put(block, flammability);
    }
    
    public static void bootStrap() {
        final FireBlock fireBlock = (FireBlock)Blocks.FIRE;
        fireBlock.setFlammable(Blocks.OAK_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.CHERRY_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_PLANKS, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_MOSAIC, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.CHERRY_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_MOSAIC_SLAB, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.CHERRY_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_FENCE_GATE, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.CHERRY_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_FENCE, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.BIRCH_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.ACACIA_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.CHERRY_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_MOSAIC_STAIRS, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.SPRUCE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.BIRCH_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.JUNGLE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.ACACIA_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.CHERRY_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.PALE_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.DARK_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.MANGROVE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.BAMBOO_BLOCK, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_SPRUCE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_BIRCH_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_JUNGLE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_ACACIA_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_CHERRY_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_DARK_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_PALE_OAK_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_MANGROVE_LOG, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_BAMBOO_BLOCK, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_SPRUCE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_BIRCH_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_JUNGLE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_ACACIA_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_CHERRY_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_DARK_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_PALE_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.STRIPPED_MANGROVE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.SPRUCE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.BIRCH_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.JUNGLE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.ACACIA_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.CHERRY_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.PALE_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.DARK_OAK_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.MANGROVE_WOOD, 5, 5);
        fireBlock.setFlammable(Blocks.MANGROVE_ROOTS, 5, 20);
        fireBlock.setFlammable(Blocks.OAK_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.SPRUCE_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.BIRCH_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.JUNGLE_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.ACACIA_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.CHERRY_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.DARK_OAK_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.PALE_OAK_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.MANGROVE_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.BOOKSHELF, 30, 20);
        fireBlock.setFlammable(Blocks.TNT, 15, 100);
        fireBlock.setFlammable(Blocks.SHORT_GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.FERN, 60, 100);
        fireBlock.setFlammable(Blocks.DEAD_BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.SHORT_DRY_GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.TALL_DRY_GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.SUNFLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.LILAC, 60, 100);
        fireBlock.setFlammable(Blocks.ROSE_BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.PEONY, 60, 100);
        fireBlock.setFlammable(Blocks.TALL_GRASS, 60, 100);
        fireBlock.setFlammable(Blocks.LARGE_FERN, 60, 100);
        fireBlock.setFlammable(Blocks.DANDELION, 60, 100);
        fireBlock.setFlammable(Blocks.POPPY, 60, 100);
        fireBlock.setFlammable(Blocks.OPEN_EYEBLOSSOM, 60, 100);
        fireBlock.setFlammable(Blocks.CLOSED_EYEBLOSSOM, 60, 100);
        fireBlock.setFlammable(Blocks.BLUE_ORCHID, 60, 100);
        fireBlock.setFlammable(Blocks.ALLIUM, 60, 100);
        fireBlock.setFlammable(Blocks.AZURE_BLUET, 60, 100);
        fireBlock.setFlammable(Blocks.RED_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.ORANGE_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.WHITE_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.PINK_TULIP, 60, 100);
        fireBlock.setFlammable(Blocks.OXEYE_DAISY, 60, 100);
        fireBlock.setFlammable(Blocks.CORNFLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.LILY_OF_THE_VALLEY, 60, 100);
        fireBlock.setFlammable(Blocks.TORCHFLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.PITCHER_PLANT, 60, 100);
        fireBlock.setFlammable(Blocks.WITHER_ROSE, 60, 100);
        fireBlock.setFlammable(Blocks.PINK_PETALS, 60, 100);
        fireBlock.setFlammable(Blocks.WILDFLOWERS, 60, 100);
        fireBlock.setFlammable(Blocks.LEAF_LITTER, 60, 100);
        fireBlock.setFlammable(Blocks.CACTUS_FLOWER, 60, 100);
        fireBlock.setFlammable(Blocks.WHITE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.ORANGE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.MAGENTA_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIGHT_BLUE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.YELLOW_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIME_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.PINK_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.GRAY_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.LIGHT_GRAY_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.CYAN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.PURPLE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BLUE_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BROWN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.GREEN_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.RED_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.BLACK_WOOL, 30, 60);
        fireBlock.setFlammable(Blocks.VINE, 15, 100);
        fireBlock.setFlammable(Blocks.COAL_BLOCK, 5, 5);
        fireBlock.setFlammable(Blocks.HAY_BLOCK, 60, 20);
        fireBlock.setFlammable(Blocks.TARGET, 15, 20);
        fireBlock.setFlammable(Blocks.WHITE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.ORANGE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.MAGENTA_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIGHT_BLUE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.YELLOW_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIME_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.PINK_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.GRAY_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.LIGHT_GRAY_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.CYAN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.PURPLE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BLUE_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BROWN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.GREEN_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.RED_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.BLACK_CARPET, 60, 20);
        fireBlock.setFlammable(Blocks.PALE_MOSS_BLOCK, 5, 100);
        fireBlock.setFlammable(Blocks.PALE_MOSS_CARPET, 5, 100);
        fireBlock.setFlammable(Blocks.PALE_HANGING_MOSS, 5, 100);
        fireBlock.setFlammable(Blocks.DRIED_KELP_BLOCK, 30, 60);
        fireBlock.setFlammable(Blocks.BAMBOO, 60, 60);
        fireBlock.setFlammable(Blocks.SCAFFOLDING, 60, 60);
        fireBlock.setFlammable(Blocks.LECTERN, 30, 20);
        fireBlock.setFlammable(Blocks.COMPOSTER, 5, 20);
        fireBlock.setFlammable(Blocks.SWEET_BERRY_BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.BEEHIVE, 5, 20);
        fireBlock.setFlammable(Blocks.BEE_NEST, 30, 20);
        fireBlock.setFlammable(Blocks.AZALEA_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.FLOWERING_AZALEA_LEAVES, 30, 60);
        fireBlock.setFlammable(Blocks.CAVE_VINES, 15, 60);
        fireBlock.setFlammable(Blocks.CAVE_VINES_PLANT, 15, 60);
        fireBlock.setFlammable(Blocks.SPORE_BLOSSOM, 60, 100);
        fireBlock.setFlammable(Blocks.AZALEA, 30, 60);
        fireBlock.setFlammable(Blocks.FLOWERING_AZALEA, 30, 60);
        fireBlock.setFlammable(Blocks.BIG_DRIPLEAF, 60, 100);
        fireBlock.setFlammable(Blocks.BIG_DRIPLEAF_STEM, 60, 100);
        fireBlock.setFlammable(Blocks.SMALL_DRIPLEAF, 60, 100);
        fireBlock.setFlammable(Blocks.HANGING_ROOTS, 30, 60);
        fireBlock.setFlammable(Blocks.GLOW_LICHEN, 15, 100);
        fireBlock.setFlammable(Blocks.FIREFLY_BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.BUSH, 60, 100);
        fireBlock.setFlammable(Blocks.ACACIA_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.BAMBOO_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.BIRCH_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.CHERRY_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.DARK_OAK_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.JUNGLE_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.MANGROVE_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.OAK_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.PALE_OAK_SHELF, 30, 20);
        fireBlock.setFlammable(Blocks.SPRUCE_SHELF, 30, 20);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FireBlock::new);
        AGE = BlockStateProperties.AGE_15;
        NORTH = PipeBlock.NORTH;
        EAST = PipeBlock.EAST;
        SOUTH = PipeBlock.SOUTH;
        WEST = PipeBlock.WEST;
        UP = PipeBlock.UP;
        PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(directionEntry -> directionEntry.getKey() != Direction.DOWN).collect((Collector<? super Object, ?, Map<Direction, BooleanProperty>>)Util.toMap());
    }
}
