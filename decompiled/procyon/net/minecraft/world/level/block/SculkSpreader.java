// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.google.common.collect.Lists;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import com.mojang.serialization.Codec;
import java.util.Set;
import net.minecraft.core.Vec3i;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Direction;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import net.minecraft.util.RandomSource;
import org.bukkit.event.block.SculkBloomEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.tags.BlockTags;
import java.util.ArrayList;
import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.tags.TagKey;

public class SculkSpreader
{
    public static final int MAX_GROWTH_RATE_RADIUS = 24;
    public static final int MAX_CHARGE = 1000;
    public static final float MAX_DECAY_FACTOR = 0.5f;
    private static final int MAX_CURSORS = 32;
    public static final int SHRIEKER_PLACEMENT_RATE = 11;
    public static final int MAX_CURSOR_DISTANCE = 1024;
    final boolean isWorldGeneration;
    private final TagKey<Block> replaceableBlocks;
    private final int growthSpawnCost;
    private final int noGrowthRadius;
    private final int chargeDecayRate;
    private final int additionalDecayRate;
    private List<ChargeCursor> cursors;
    public Level level;
    
    public SculkSpreader(final boolean isWorldGeneration, final TagKey<Block> replaceableBlocks, final int growthSpawnCost, final int noGrowthRadius, final int chargeDecayRate, final int additionalDecayRate) {
        this.cursors = new ArrayList<ChargeCursor>();
        this.isWorldGeneration = isWorldGeneration;
        this.replaceableBlocks = replaceableBlocks;
        this.growthSpawnCost = growthSpawnCost;
        this.noGrowthRadius = noGrowthRadius;
        this.chargeDecayRate = chargeDecayRate;
        this.additionalDecayRate = additionalDecayRate;
    }
    
    public static SculkSpreader createLevelSpreader() {
        return new SculkSpreader(false, BlockTags.SCULK_REPLACEABLE, 10, 4, 10, 5);
    }
    
    public static SculkSpreader createWorldGenSpreader() {
        return new SculkSpreader(true, BlockTags.SCULK_REPLACEABLE_WORLD_GEN, 50, 1, 5, 10);
    }
    
    public TagKey<Block> replaceableBlocks() {
        return this.replaceableBlocks;
    }
    
    public int growthSpawnCost() {
        return this.growthSpawnCost;
    }
    
    public int noGrowthRadius() {
        return this.noGrowthRadius;
    }
    
    public int chargeDecayRate() {
        return this.chargeDecayRate;
    }
    
    public int additionalDecayRate() {
        return this.additionalDecayRate;
    }
    
    public boolean isWorldGeneration() {
        return this.isWorldGeneration;
    }
    
    @VisibleForTesting
    public List<ChargeCursor> getCursors() {
        return this.cursors;
    }
    
    public void clear() {
        this.cursors.clear();
    }
    
    public void load(final ValueInput input) {
        this.cursors.clear();
        input.read("cursors", ChargeCursor.CODEC.sizeLimitedListOf(32)).orElse(List.of()).forEach(cursor -> this.addCursor(cursor, false));
    }
    
    public void save(final ValueOutput output) {
        output.store("cursors", ChargeCursor.CODEC.listOf(), this.cursors);
        if (SharedConstants.DEBUG_SCULK_CATALYST) {
            final int i = this.getCursors().stream().map((Function<? super Object, ? extends Integer>)ChargeCursor::getCharge).reduce(0, Integer::sum);
            final int i2 = this.getCursors().stream().map(chargeCursor -> 1).reduce(0, Integer::sum);
            final int i3 = this.getCursors().stream().map((Function<? super Object, ? extends Integer>)ChargeCursor::getCharge).reduce(0, Math::max);
            output.putInt("stats.total", i);
            output.putInt("stats.count", i2);
            output.putInt("stats.max", i3);
            output.putInt("stats.avg", i / (i2 + 1));
        }
    }
    
    public void addCursors(final BlockPos pos, int charge) {
        while (charge > 0) {
            final int min = Math.min(charge, 1000);
            this.addCursor(new ChargeCursor(pos, min), true);
            charge -= min;
        }
    }
    
    private void addCursor(final ChargeCursor cursor, final boolean fireEvent) {
        if (this.cursors.size() < 32) {
            if (!this.isWorldGeneration() && fireEvent) {
                final CraftBlock bukkitBlock = CraftBlock.at(this.level, cursor.pos);
                final SculkBloomEvent event = new SculkBloomEvent(bukkitBlock, cursor.getCharge());
                if (!event.callEvent()) {
                    return;
                }
                cursor.charge = event.getCharge();
            }
            this.cursors.add(cursor);
        }
    }
    
    public void updateCursors(final LevelAccessor level, final BlockPos pos, final RandomSource random, final boolean shouldConvertBlocks) {
        if (!this.cursors.isEmpty()) {
            final List<ChargeCursor> list = new ArrayList<ChargeCursor>();
            final Map<BlockPos, ChargeCursor> map = new HashMap<BlockPos, ChargeCursor>();
            final Object2IntMap<BlockPos> map2 = new Object2IntOpenHashMap<BlockPos>();
            for (final ChargeCursor chargeCursor : this.cursors) {
                if (!chargeCursor.isPosUnreasonable(pos)) {
                    chargeCursor.update(level, pos, random, this, shouldConvertBlocks);
                    if (chargeCursor.charge <= 0) {
                        level.levelEvent(3006, chargeCursor.getPos(), 0);
                    }
                    else {
                        final BlockPos pos2 = chargeCursor.getPos();
                        map2.computeInt(pos2, (blockPos, integer) -> ((integer == null) ? 0 : integer) + chargeCursor.charge);
                        final ChargeCursor chargeCursor2 = map.get(pos2);
                        if (chargeCursor2 == null) {
                            map.put(pos2, chargeCursor);
                            list.add(chargeCursor);
                        }
                        else if (!this.isWorldGeneration() && chargeCursor.charge + chargeCursor2.charge <= 1000) {
                            chargeCursor2.mergeWith(chargeCursor);
                        }
                        else {
                            list.add(chargeCursor);
                            if (chargeCursor.charge >= chargeCursor2.charge) {
                                continue;
                            }
                            map.put(pos2, chargeCursor);
                        }
                    }
                }
            }
            for (final Object2IntMap.Entry<BlockPos> entry : map2.object2IntEntrySet()) {
                final BlockPos pos2 = entry.getKey();
                final int intValue = entry.getIntValue();
                final ChargeCursor chargeCursor3 = map.get(pos2);
                final Collection<Direction> collection = (chargeCursor3 == null) ? null : chargeCursor3.getFacingData();
                if (intValue > 0 && collection != null) {
                    final int i = (int)(Math.log1p(intValue) / 2.299999952316284) + 1;
                    final int i2 = (i << 6) + MultifaceBlock.pack(collection);
                    level.levelEvent(3006, pos2, i2);
                }
            }
            this.cursors = list;
        }
    }
    
    public static class ChargeCursor
    {
        private static final ObjectArrayList<Vec3i> NON_CORNER_NEIGHBOURS;
        public static final int MAX_CURSOR_DECAY_DELAY = 1;
        private BlockPos pos;
        int charge;
        private int updateDelay;
        private int decayDelay;
        private Set<Direction> facings;
        private static final Codec<Set<Direction>> DIRECTION_SET;
        public static final Codec<ChargeCursor> CODEC;
        
        private ChargeCursor(final BlockPos pos, final int charge, final int decayDelay, final int updateDelay, final Optional<Set<Direction>> facings) {
            this.pos = pos;
            this.charge = charge;
            this.decayDelay = decayDelay;
            this.updateDelay = updateDelay;
            this.facings = facings.orElse(null);
        }
        
        public ChargeCursor(final BlockPos pos, final int charge) {
            this(pos, charge, 1, 0, Optional.empty());
        }
        
        public BlockPos getPos() {
            return this.pos;
        }
        
        boolean isPosUnreasonable(final BlockPos pos) {
            return this.pos.distChessboard(pos) > 1024;
        }
        
        public int getCharge() {
            return this.charge;
        }
        
        public int getDecayDelay() {
            return this.decayDelay;
        }
        
        public Set<Direction> getFacingData() {
            return this.facings;
        }
        
        private boolean shouldUpdate(final LevelAccessor level, final BlockPos pos, final boolean isWorldGeneration) {
            if (this.charge > 0) {
                if (!isWorldGeneration) {
                    if (!(level instanceof ServerLevel)) {
                        return false;
                    }
                    final ServerLevel serverLevel = (ServerLevel)level;
                    if (!serverLevel.shouldTickBlocksAt(pos)) {
                        return false;
                    }
                }
                return true;
            }
            return false;
        }
        
        public void update(final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader, final boolean shouldConvertBlocks) {
            if (this.shouldUpdate(level, pos, spreader.isWorldGeneration)) {
                if (this.updateDelay > 0) {
                    --this.updateDelay;
                }
                else {
                    BlockState blockState = level.getBlockState(this.pos);
                    SculkBehaviour blockBehaviour = getBlockBehaviour(blockState);
                    if (shouldConvertBlocks && blockBehaviour.attemptSpreadVein(level, this.pos, blockState, this.facings, spreader.isWorldGeneration())) {
                        if (blockBehaviour.canChangeBlockStateOnSpread()) {
                            blockState = level.getBlockState(this.pos);
                            blockBehaviour = getBlockBehaviour(blockState);
                        }
                        level.playSound(null, this.pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0f, 1.0f);
                    }
                    this.charge = blockBehaviour.attemptUseCharge(this, level, pos, random, spreader, shouldConvertBlocks);
                    if (this.charge <= 0) {
                        blockBehaviour.onDischarged(level, blockState, this.pos, random);
                    }
                    else {
                        final BlockPos validMovementPos = getValidMovementPos(level, this.pos, random);
                        if (validMovementPos != null) {
                            blockBehaviour.onDischarged(level, blockState, this.pos, random);
                            this.pos = validMovementPos.immutable();
                            if (spreader.isWorldGeneration() && !this.pos.closerThan(new Vec3i(pos.getX(), this.pos.getY(), pos.getZ()), 15.0)) {
                                this.charge = 0;
                                return;
                            }
                            blockState = level.getBlockState(validMovementPos);
                        }
                        if (blockState.getBlock() instanceof SculkBehaviour) {
                            this.facings = MultifaceBlock.availableFaces(blockState);
                        }
                        this.decayDelay = blockBehaviour.updateDecayDelay(this.decayDelay);
                        this.updateDelay = blockBehaviour.getSculkSpreadDelay();
                    }
                }
            }
        }
        
        void mergeWith(final ChargeCursor cursor) {
            this.charge += cursor.charge;
            cursor.charge = 0;
            this.updateDelay = Math.min(this.updateDelay, cursor.updateDelay);
        }
        
        private static SculkBehaviour getBlockBehaviour(final BlockState state) {
            final Block block = state.getBlock();
            SculkBehaviour default1;
            if (block instanceof final SculkBehaviour sculkBehaviour2) {
                final SculkBehaviour sculkBehaviour = default1 = sculkBehaviour2;
            }
            else {
                default1 = SculkBehaviour.DEFAULT;
            }
            return default1;
        }
        
        private static List<Vec3i> getRandomizedNonCornerNeighbourOffsets(final RandomSource random) {
            return Util.shuffledCopy(ChargeCursor.NON_CORNER_NEIGHBOURS, random);
        }
        
        private static BlockPos getValidMovementPos(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
            final BlockPos.MutableBlockPos mutableBlockPos2 = pos.mutable();
            for (final Vec3i vec3i : getRandomizedNonCornerNeighbourOffsets(random)) {
                mutableBlockPos2.setWithOffset(pos, vec3i);
                final BlockState blockState = level.getBlockState(mutableBlockPos2);
                if (blockState.getBlock() instanceof SculkBehaviour && isMovementUnobstructed(level, pos, mutableBlockPos2)) {
                    mutableBlockPos.set(mutableBlockPos2);
                    if (SculkVeinBlock.hasSubstrateAccess(level, blockState, mutableBlockPos2)) {
                        break;
                    }
                    continue;
                }
            }
            return mutableBlockPos.equals(pos) ? null : mutableBlockPos;
        }
        
        private static boolean isMovementUnobstructed(final LevelAccessor level, final BlockPos fromPos, final BlockPos toPos) {
            if (fromPos.distManhattan(toPos) == 1) {
                return true;
            }
            final BlockPos blockPos = toPos.subtract(fromPos);
            final Direction direction = Direction.fromAxisAndDirection(Direction.Axis.X, (blockPos.getX() < 0) ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            final Direction direction2 = Direction.fromAxisAndDirection(Direction.Axis.Y, (blockPos.getY() < 0) ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            final Direction direction3 = Direction.fromAxisAndDirection(Direction.Axis.Z, (blockPos.getZ() < 0) ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            if (blockPos.getX() == 0) {
                return isUnobstructed(level, fromPos, direction2) || isUnobstructed(level, fromPos, direction3);
            }
            return (blockPos.getY() == 0) ? (isUnobstructed(level, fromPos, direction) || isUnobstructed(level, fromPos, direction3)) : (isUnobstructed(level, fromPos, direction) || isUnobstructed(level, fromPos, direction2));
        }
        
        private static boolean isUnobstructed(final LevelAccessor level, final BlockPos pos, final Direction direction) {
            final BlockPos blockPos = pos.relative(direction);
            return !level.getBlockState(blockPos).isFaceSturdy(level, blockPos, direction.getOpposite());
        }
        
        static {
            NON_CORNER_NEIGHBOURS = Util.make(new ObjectArrayList<Vec3i>(18), list -> {
                BlockPos.betweenClosedStream(new BlockPos(-1, -1, -1), new BlockPos(1, 1, 1)).filter(candidatePos -> (candidatePos.getX() == 0 || candidatePos.getY() == 0 || candidatePos.getZ() == 0) && !candidatePos.equals(BlockPos.ZERO)).map((Function<? super BlockPos, ?>)BlockPos::immutable);
                Objects.requireNonNull(list);
                final Stream<Object> stream;
                stream.forEach(list::add);
                return;
            });
            DIRECTION_SET = Direction.CODEC.listOf().xmap(directions -> Sets.newEnumSet(directions, Direction.class), (Function<? super Set<Direction>, ? extends List<Object>>)Lists::newArrayList);
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockPos.CODEC.fieldOf("pos").forGetter(ChargeCursor::getPos), Codec.intRange(0, 1000).fieldOf("charge").orElse(0).forGetter(ChargeCursor::getCharge), Codec.intRange(0, 1).fieldOf("decay_delay").orElse(1).forGetter(ChargeCursor::getDecayDelay), Codec.intRange(0, Integer.MAX_VALUE).fieldOf("update_delay").orElse(0).forGetter(cursor -> cursor.updateDelay), ChargeCursor.DIRECTION_SET.lenientOptionalFieldOf("facings").forGetter(cursor -> Optional.ofNullable(cursor.getFacingData()))).apply(instance, ChargeCursor::new));
        }
    }
}
