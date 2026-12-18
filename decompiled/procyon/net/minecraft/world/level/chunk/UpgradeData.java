// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StemBlock;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import com.google.common.collect.Sets;
import java.util.IdentityHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import com.google.common.collect.Lists;
import net.minecraft.world.level.LevelHeightAccessor;
import java.util.Set;
import java.util.Map;
import java.util.EnumSet;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.SavedTick;
import java.util.List;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction8;
import org.slf4j.Logger;

public class UpgradeData
{
    private static final Logger LOGGER;
    public static final UpgradeData EMPTY;
    private static final String TAG_INDICES = "Indices";
    private static final Direction8[] DIRECTIONS;
    private static final Codec<List<SavedTick<Block>>> BLOCK_TICKS_CODEC;
    private static final Codec<List<SavedTick<Fluid>>> FLUID_TICKS_CODEC;
    private final EnumSet<Direction8> sides;
    private final List<SavedTick<Block>> neighborBlockTicks;
    private final List<SavedTick<Fluid>> neighborFluidTicks;
    private final int[][] index;
    static final Map<Block, BlockFixer> MAP;
    static final Set<BlockFixer> CHUNKY_FIXERS;
    
    private UpgradeData(final LevelHeightAccessor level) {
        this.sides = EnumSet.noneOf(Direction8.class);
        this.neighborBlockTicks = (List<SavedTick<Block>>)Lists.newArrayList();
        this.neighborFluidTicks = (List<SavedTick<Fluid>>)Lists.newArrayList();
        this.index = new int[level.getSectionsCount()][];
    }
    
    public UpgradeData(final CompoundTag tag, final LevelHeightAccessor level) {
        this(level);
        tag.getCompound("Indices").ifPresent(compoundTag -> {
            for (int j = 0; j < this.index.length; ++j) {
                this.index[j] = compoundTag.getIntArray(String.valueOf(j)).orElse(null);
            }
            return;
        });
        final int intOr = tag.getIntOr("Sides", 0);
        for (final Direction8 direction8 : Direction8.values()) {
            if ((intOr & 1 << direction8.ordinal()) != 0x0) {
                this.sides.add(direction8);
            }
        }
        final Optional<List<SavedTick<Block>>> read = tag.read("neighbor_block_ticks", UpgradeData.BLOCK_TICKS_CODEC);
        final List<SavedTick<Block>> neighborBlockTicks = this.neighborBlockTicks;
        Objects.requireNonNull(neighborBlockTicks);
        read.ifPresent(neighborBlockTicks::addAll);
        final Optional<List<SavedTick<Fluid>>> read2 = tag.read("neighbor_fluid_ticks", UpgradeData.FLUID_TICKS_CODEC);
        final List<SavedTick<Fluid>> neighborFluidTicks = this.neighborFluidTicks;
        Objects.requireNonNull(neighborFluidTicks);
        read2.ifPresent(neighborFluidTicks::addAll);
    }
    
    private UpgradeData(final UpgradeData other) {
        this.sides = EnumSet.noneOf(Direction8.class);
        this.neighborBlockTicks = (List<SavedTick<Block>>)Lists.newArrayList();
        this.neighborFluidTicks = (List<SavedTick<Fluid>>)Lists.newArrayList();
        this.sides.addAll((Collection<?>)other.sides);
        this.neighborBlockTicks.addAll(other.neighborBlockTicks);
        this.neighborFluidTicks.addAll(other.neighborFluidTicks);
        this.index = new int[other.index.length][];
        for (int i = 0; i < other.index.length; ++i) {
            final int[] ints = other.index[i];
            this.index[i] = (int[])((ints != null) ? IntArrays.copy(ints) : null);
        }
    }
    
    private static <T> void filterTickList(final int chunkX, final int chunkZ, final List<SavedTick<T>> ticks) {
        final Iterator<SavedTick<T>> iterator = ticks.iterator();
        while (iterator.hasNext()) {
            final SavedTick<T> tick = iterator.next();
            final BlockPos tickPos = tick.pos();
            final int tickCX = tickPos.getX() >> 4;
            final int tickCZ = tickPos.getZ() >> 4;
            final int dist = Math.max(Math.abs(chunkX - tickCX), Math.abs(chunkZ - tickCZ));
            if (dist != 1) {
                UpgradeData.LOGGER.warn("Neighbour tick '" + String.valueOf(tick) + "' serialized in chunk (" + chunkX + "," + chunkZ + ") is too far (" + tickCX + "," + tickCZ);
                iterator.remove();
            }
        }
    }
    
    public void upgrade(final LevelChunk chunk) {
        this.upgradeInside(chunk);
        for (final Direction8 direction8 : UpgradeData.DIRECTIONS) {
            upgradeSides(chunk, direction8);
        }
        filterTickList(chunk.locX, chunk.locZ, this.neighborBlockTicks);
        filterTickList(chunk.locX, chunk.locZ, this.neighborFluidTicks);
        final Level level = chunk.getLevel();
        this.neighborBlockTicks.forEach(savedTick -> {
            final Block block = (savedTick.type() == Blocks.AIR) ? level.getBlockState(savedTick.pos()).getBlock() : savedTick.type();
            level.scheduleTick(savedTick.pos(), block, savedTick.delay(), savedTick.priority());
            return;
        });
        this.neighborFluidTicks.forEach(savedTick -> {
            final Fluid fluid = (savedTick.type() == Fluids.EMPTY) ? level.getFluidState(savedTick.pos()).getType() : savedTick.type();
            level.scheduleTick(savedTick.pos(), fluid, savedTick.delay(), savedTick.priority());
            return;
        });
        BlockFixers.values();
        UpgradeData.CHUNKY_FIXERS.forEach(blockFixer -> blockFixer.processChunk(level));
    }
    
    private static void upgradeSides(final LevelChunk chunk, final Direction8 side) {
        final Level level = chunk.getLevel();
        if (chunk.getUpgradeData().sides.remove(side)) {
            final Set<Direction> directions = side.getDirections();
            final int i = 0;
            final int i2 = 15;
            final boolean flag = directions.contains(Direction.EAST);
            final boolean flag2 = directions.contains(Direction.WEST);
            final boolean flag3 = directions.contains(Direction.SOUTH);
            final boolean flag4 = directions.contains(Direction.NORTH);
            final boolean flag5 = directions.size() == 1;
            final ChunkPos pos = chunk.getPos();
            final int i3 = pos.getMinBlockX() + ((!flag5 || (!flag4 && !flag3)) ? (flag2 ? 0 : 15) : 1);
            final int i4 = pos.getMinBlockX() + ((!flag5 || (!flag4 && !flag3)) ? (flag2 ? 0 : 15) : 14);
            final int i5 = pos.getMinBlockZ() + ((!flag5 || (!flag && !flag2)) ? (flag4 ? 0 : 15) : 1);
            final int i6 = pos.getMinBlockZ() + ((!flag5 || (!flag && !flag2)) ? (flag4 ? 0 : 15) : 14);
            final Direction[] directions2 = Direction.VALUES;
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (final BlockPos blockPos : BlockPos.betweenClosed(i3, level.getMinY(), i5, i4, level.getMaxY(), i6)) {
                BlockState blockState2;
                final BlockState blockState = blockState2 = level.getBlockState(blockPos);
                for (final Direction direction : directions2) {
                    mutableBlockPos.setWithOffset(blockPos, direction);
                    blockState2 = updateState(blockState2, direction, level, blockPos, mutableBlockPos);
                }
                Block.updateOrDestroy(blockState, blockState2, level, blockPos, 18);
            }
        }
    }
    
    private static BlockState updateState(final BlockState state, final Direction direction, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
        return UpgradeData.MAP.getOrDefault(state.getBlock(), BlockFixers.DEFAULT).updateShape(state, direction, level.getBlockState(offsetPos), level, pos, offsetPos);
    }
    
    private void upgradeInside(final LevelChunk chunk) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
        final ChunkPos pos = chunk.getPos();
        final LevelAccessor level = chunk.getLevel();
        for (int i = 0; i < this.index.length; ++i) {
            final LevelChunkSection section = chunk.getSection(i);
            final int[] ints = this.index[i];
            this.index[i] = null;
            if (ints != null && ints.length > 0) {
                final Direction[] directions = Direction.VALUES;
                final PalettedContainer<BlockState> states = section.getStates();
                final int sectionYFromSectionIndex = chunk.getSectionYFromSectionIndex(i);
                final int blockPosCoord = SectionPos.sectionToBlockCoord(sectionYFromSectionIndex);
                for (final int i2 : ints) {
                    final int i3 = i2 & 0xF;
                    final int i4 = i2 >> 8 & 0xF;
                    final int i5 = i2 >> 4 & 0xF;
                    mutableBlockPos.set(pos.getMinBlockX() + i3, blockPosCoord + i4, pos.getMinBlockZ() + i5);
                    BlockState blockState2;
                    final BlockState blockState = blockState2 = states.get(i2);
                    for (final Direction direction : directions) {
                        mutableBlockPos2.setWithOffset(mutableBlockPos, direction);
                        if (SectionPos.blockToSectionCoord(mutableBlockPos.getX()) == pos.x && SectionPos.blockToSectionCoord(mutableBlockPos.getZ()) == pos.z) {
                            blockState2 = updateState(blockState2, direction, level, mutableBlockPos, mutableBlockPos2);
                        }
                    }
                    Block.updateOrDestroy(blockState, blockState2, level, mutableBlockPos, 18);
                }
            }
        }
        for (int ix = 0; ix < this.index.length; ++ix) {
            if (this.index[ix] != null) {
                UpgradeData.LOGGER.warn("Discarding update data for section {} for chunk ({} {})", level.getSectionYFromSectionIndex(ix), pos.x, pos.z);
            }
            this.index[ix] = null;
        }
    }
    
    public boolean isEmpty() {
        for (final int[] ints : this.index) {
            if (ints != null) {
                return false;
            }
        }
        return this.sides.isEmpty();
    }
    
    public CompoundTag write() {
        final CompoundTag compoundTag = new CompoundTag();
        final CompoundTag compoundTag2 = new CompoundTag();
        for (int i = 0; i < this.index.length; ++i) {
            final String string = String.valueOf(i);
            if (this.index[i] != null && this.index[i].length != 0) {
                compoundTag2.putIntArray(string, this.index[i]);
            }
        }
        if (!compoundTag2.isEmpty()) {
            compoundTag.put("Indices", compoundTag2);
        }
        int ix = 0;
        for (final Direction8 direction8 : this.sides) {
            ix |= 1 << direction8.ordinal();
        }
        compoundTag.putByte("Sides", (byte)ix);
        if (!this.neighborBlockTicks.isEmpty()) {
            compoundTag.store("neighbor_block_ticks", UpgradeData.BLOCK_TICKS_CODEC, this.neighborBlockTicks);
        }
        if (!this.neighborFluidTicks.isEmpty()) {
            compoundTag.store("neighbor_fluid_ticks", UpgradeData.FLUID_TICKS_CODEC, this.neighborFluidTicks);
        }
        return compoundTag;
    }
    
    public UpgradeData copy() {
        return (this == UpgradeData.EMPTY) ? UpgradeData.EMPTY : new UpgradeData(this);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY = new UpgradeData(EmptyBlockGetter.INSTANCE);
        DIRECTIONS = Direction8.values();
        BLOCK_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.BLOCK.byNameCodec().orElse(Blocks.AIR)).listOf();
        FLUID_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.FLUID.byNameCodec().orElse(Fluids.EMPTY)).listOf();
        MAP = new IdentityHashMap<Block, BlockFixer>();
        CHUNKY_FIXERS = Sets.newHashSet();
    }
    
    public interface BlockFixer
    {
        BlockState updateShape(final BlockState p0, final Direction p1, final BlockState p2, final LevelAccessor p3, final BlockPos p4, final BlockPos p5);
        
        default void processChunk(final LevelAccessor level) {
        }
    }
    
    enum BlockFixers implements BlockFixer permits UpgradeData$BlockFixers$1, UpgradeData$BlockFixers$2, UpgradeData$BlockFixers$3, UpgradeData$BlockFixers$4, UpgradeData$BlockFixers$5
    {
        BLACKLIST(new Block[] { Blocks.OBSERVER, Blocks.NETHER_PORTAL, Blocks.WHITE_CONCRETE_POWDER, Blocks.ORANGE_CONCRETE_POWDER, Blocks.MAGENTA_CONCRETE_POWDER, Blocks.LIGHT_BLUE_CONCRETE_POWDER, Blocks.YELLOW_CONCRETE_POWDER, Blocks.LIME_CONCRETE_POWDER, Blocks.PINK_CONCRETE_POWDER, Blocks.GRAY_CONCRETE_POWDER, Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.CYAN_CONCRETE_POWDER, Blocks.PURPLE_CONCRETE_POWDER, Blocks.BLUE_CONCRETE_POWDER, Blocks.BROWN_CONCRETE_POWDER, Blocks.GREEN_CONCRETE_POWDER, Blocks.RED_CONCRETE_POWDER, Blocks.BLACK_CONCRETE_POWDER, Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.DRAGON_EGG, Blocks.GRAVEL, Blocks.SAND, Blocks.RED_SAND, Blocks.OAK_SIGN, Blocks.SPRUCE_SIGN, Blocks.BIRCH_SIGN, Blocks.ACACIA_SIGN, Blocks.CHERRY_SIGN, Blocks.JUNGLE_SIGN, Blocks.DARK_OAK_SIGN, Blocks.PALE_OAK_SIGN, Blocks.OAK_WALL_SIGN, Blocks.SPRUCE_WALL_SIGN, Blocks.BIRCH_WALL_SIGN, Blocks.ACACIA_WALL_SIGN, Blocks.JUNGLE_WALL_SIGN, Blocks.DARK_OAK_WALL_SIGN, Blocks.PALE_OAK_WALL_SIGN, Blocks.OAK_HANGING_SIGN, Blocks.SPRUCE_HANGING_SIGN, Blocks.BIRCH_HANGING_SIGN, Blocks.ACACIA_HANGING_SIGN, Blocks.JUNGLE_HANGING_SIGN, Blocks.DARK_OAK_HANGING_SIGN, Blocks.PALE_OAK_HANGING_SIGN, Blocks.OAK_WALL_HANGING_SIGN, Blocks.SPRUCE_WALL_HANGING_SIGN, Blocks.BIRCH_WALL_HANGING_SIGN, Blocks.ACACIA_WALL_HANGING_SIGN, Blocks.JUNGLE_WALL_HANGING_SIGN, Blocks.DARK_OAK_WALL_HANGING_SIGN, Blocks.PALE_OAK_WALL_HANGING_SIGN }) {
            @Override
            public BlockState updateShape(final BlockState state, final Direction direction, final BlockState offsetState, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
                return state;
            }
        }, 
        DEFAULT(new Block[0]) {
            @Override
            public BlockState updateShape(final BlockState state, final Direction direction, final BlockState offsetState, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
                return state.updateShape(level, level, pos, direction, offsetPos, level.getBlockState(offsetPos), level.getRandom());
            }
        }, 
        CHEST(new Block[] { Blocks.CHEST, Blocks.TRAPPED_CHEST }) {
            @Override
            public BlockState updateShape(final BlockState state, final Direction direction, final BlockState offsetState, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
                if (offsetState.is(state.getBlock()) && direction.getAxis().isHorizontal() && state.getValue(ChestBlock.TYPE) == ChestType.SINGLE && offsetState.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
                    final Direction direction2 = state.getValue(ChestBlock.FACING);
                    if (direction.getAxis() != direction2.getAxis() && direction2 == offsetState.getValue(ChestBlock.FACING)) {
                        final ChestType chestType = (direction == direction2.getClockWise()) ? ChestType.LEFT : ChestType.RIGHT;
                        level.setBlock(offsetPos, ((StateHolder<O, BlockState>)offsetState).setValue(ChestBlock.TYPE, chestType.getOpposite()), 18);
                        if (direction2 == Direction.NORTH || direction2 == Direction.EAST) {
                            final BlockEntity blockEntity = level.getBlockEntity(pos);
                            final BlockEntity blockEntity2 = level.getBlockEntity(offsetPos);
                            if (blockEntity instanceof ChestBlockEntity && blockEntity2 instanceof ChestBlockEntity) {
                                ChestBlockEntity.swapContents((ChestBlockEntity)blockEntity, (ChestBlockEntity)blockEntity2);
                            }
                        }
                        return ((StateHolder<O, BlockState>)state).setValue(ChestBlock.TYPE, chestType);
                    }
                }
                return state;
            }
        }, 
        LEAVES(true, new Block[] { Blocks.ACACIA_LEAVES, Blocks.CHERRY_LEAVES, Blocks.BIRCH_LEAVES, Blocks.PALE_OAK_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES }) {
            private final ThreadLocal<List<ObjectSet<BlockPos>>> queue;
            
            {
                this.queue = ThreadLocal.withInitial(() -> Lists.newArrayListWithCapacity(7));
            }
            
            @Override
            public BlockState updateShape(final BlockState state, final Direction direction, final BlockState offsetState, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
                final BlockState blockState = state.updateShape(level, level, pos, direction, offsetPos, level.getBlockState(offsetPos), level.getRandom());
                if (state != blockState) {
                    final int distanceValue = blockState.getValue((Property<Integer>)BlockStateProperties.DISTANCE);
                    final List<ObjectSet<BlockPos>> list = this.queue.get();
                    if (list.isEmpty()) {
                        for (int i = 0; i < 7; ++i) {
                            list.add(new ObjectOpenHashSet<BlockPos>());
                        }
                    }
                    list.get(distanceValue).add(pos.immutable());
                }
                return state;
            }
            
            @Override
            public void processChunk(final LevelAccessor level) {
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                final List<ObjectSet<BlockPos>> list = this.queue.get();
                for (int i = 2; i < list.size(); ++i) {
                    final int i2 = i - 1;
                    final ObjectSet<BlockPos> set = list.get(i2);
                    final ObjectSet<BlockPos> set2 = list.get(i);
                    for (final BlockPos blockPos : set) {
                        final BlockState blockState = level.getBlockState(blockPos);
                        if (blockState.getValue((Property<Integer>)BlockStateProperties.DISTANCE) >= i2) {
                            level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.DISTANCE, i2), 18);
                            if (i == 7) {
                                continue;
                            }
                            for (final Direction direction : BlockFixers.DIRECTIONS) {
                                mutableBlockPos.setWithOffset(blockPos, direction);
                                final BlockState blockState2 = level.getBlockState(mutableBlockPos);
                                if (blockState2.hasProperty(BlockStateProperties.DISTANCE) && blockState.getValue((Property<Integer>)BlockStateProperties.DISTANCE) > i) {
                                    set2.add(mutableBlockPos.immutable());
                                }
                            }
                        }
                    }
                }
                list.clear();
            }
        }, 
        STEM_BLOCK(new Block[] { Blocks.MELON_STEM, Blocks.PUMPKIN_STEM }) {
            @Override
            public BlockState updateShape(final BlockState state, final Direction direction, final BlockState offsetState, final LevelAccessor level, final BlockPos pos, final BlockPos offsetPos) {
                if (state.getValue((Property<Integer>)StemBlock.AGE) == 7) {
                    final Block block = state.is(Blocks.PUMPKIN_STEM) ? Blocks.PUMPKIN : Blocks.MELON;
                    if (offsetState.is(block)) {
                        return ((StateHolder<O, BlockState>)(state.is(Blocks.PUMPKIN_STEM) ? Blocks.ATTACHED_PUMPKIN_STEM : Blocks.ATTACHED_MELON_STEM).defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, direction);
                    }
                }
                return state;
            }
        };
        
        public static final Direction[] DIRECTIONS;
        
        private BlockFixers(final Block[] blocks) {
            this(false, blocks);
        }
        
        private BlockFixers(final boolean chunkyFixer, final Block[] blocks) {
            for (final Block block : blocks) {
                UpgradeData.MAP.put(block, this);
            }
            if (chunkyFixer) {
                UpgradeData.CHUNKY_FIXERS.add(this);
            }
        }
        
        static {
            DIRECTIONS = Direction.VALUES;
        }
    }
}
