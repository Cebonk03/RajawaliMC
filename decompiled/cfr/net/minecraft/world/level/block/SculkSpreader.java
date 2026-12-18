/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SculkBehaviour;
import net.minecraft.world.level.block.SculkVeinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.block.SculkBloomEvent;
import org.jspecify.annotations.Nullable;

public class SculkSpreader {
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
    private List<ChargeCursor> cursors = new ArrayList<ChargeCursor>();
    public Level level;
    private static transient /* synthetic */ String WfSDFNnTFz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SculkSpreader(boolean isWorldGeneration, TagKey<Block> replaceableBlocks, int growthSpawnCost, int noGrowthRadius, int chargeDecayRate, int additionalDecayRate) {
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

    public void load(ValueInput input) {
        this.cursors.clear();
        input.read("cursors", ChargeCursor.CODEC.sizeLimitedListOf(32)).orElse(List.of()).forEach(cursor -> this.addCursor((ChargeCursor)cursor, false));
    }

    public void save(ValueOutput output) {
        output.store("cursors", ChargeCursor.CODEC.listOf(), this.cursors);
        if (SharedConstants.DEBUG_SCULK_CATALYST) {
            int i = this.getCursors().stream().map(ChargeCursor::getCharge).reduce(0, Integer::sum);
            int i1 = this.getCursors().stream().map(chargeCursor -> 1).reduce(0, Integer::sum);
            int i2 = this.getCursors().stream().map(ChargeCursor::getCharge).reduce(0, Math::max);
            output.putInt("stats.total", i);
            output.putInt("stats.count", i1);
            output.putInt("stats.max", i2);
            output.putInt("stats.avg", i / (i1 + 1));
        }
    }

    public void addCursors(BlockPos pos, int charge) {
        while (charge > 0) {
            int min = Math.min(charge, 1000);
            this.addCursor(new ChargeCursor(pos, min), true);
            charge -= min;
        }
    }

    private void addCursor(ChargeCursor cursor, boolean fireEvent) {
        if (this.cursors.size() < 32) {
            if (!this.isWorldGeneration() && fireEvent) {
                CraftBlock bukkitBlock = CraftBlock.at(this.level, cursor.pos);
                SculkBloomEvent event = new SculkBloomEvent(bukkitBlock, cursor.getCharge());
                if (!event.callEvent()) {
                    return;
                }
                cursor.charge = event.getCharge();
            }
            this.cursors.add(cursor);
        }
    }

    public void updateCursors(LevelAccessor level, BlockPos pos, RandomSource random, boolean shouldConvertBlocks) {
        if (!this.cursors.isEmpty()) {
            BlockPos pos1;
            ArrayList<ChargeCursor> list = new ArrayList<ChargeCursor>();
            HashMap<BlockPos, ChargeCursor> map = new HashMap<BlockPos, ChargeCursor>();
            Object2IntOpenHashMap<BlockPos> map1 = new Object2IntOpenHashMap<BlockPos>();
            for (ChargeCursor chargeCursor : this.cursors) {
                if (chargeCursor.isPosUnreasonable(pos)) continue;
                chargeCursor.update(level, pos, random, this, shouldConvertBlocks);
                if (chargeCursor.charge <= 0) {
                    level.levelEvent(3006, chargeCursor.getPos(), 0);
                    continue;
                }
                pos1 = chargeCursor.getPos();
                map1.computeInt(pos1, (blockPos, integer) -> (integer == null ? 0 : integer) + chargeCursor.charge);
                ChargeCursor chargeCursor1 = (ChargeCursor)map.get(pos1);
                if (chargeCursor1 == null) {
                    map.put(pos1, chargeCursor);
                    list.add(chargeCursor);
                    continue;
                }
                if (!this.isWorldGeneration() && chargeCursor.charge + chargeCursor1.charge <= 1000) {
                    chargeCursor1.mergeWith(chargeCursor);
                    continue;
                }
                list.add(chargeCursor);
                if (chargeCursor.charge >= chargeCursor1.charge) continue;
                map.put(pos1, chargeCursor);
            }
            for (Object2IntMap.Entry entry : map1.object2IntEntrySet()) {
                Set<Direction> collection;
                pos1 = (BlockPos)entry.getKey();
                int intValue = entry.getIntValue();
                ChargeCursor chargeCursor2 = (ChargeCursor)map.get(pos1);
                Set<Direction> set = collection = chargeCursor2 == null ? null : chargeCursor2.getFacingData();
                if (intValue <= 0 || collection == null) continue;
                int i = (int)(Math.log1p(intValue) / (double)2.3f) + 1;
                int i1 = (i << 6) + MultifaceBlock.pack(collection);
                level.levelEvent(3006, pos1, i1);
            }
            this.cursors = list;
        }
    }

    public static class ChargeCursor {
        private static final ObjectArrayList<Vec3i> NON_CORNER_NEIGHBOURS = Util.make(new ObjectArrayList(18), list -> BlockPos.betweenClosedStream(new BlockPos(-1, -1, -1), new BlockPos(1, 1, 1)).filter(candidatePos -> (candidatePos.getX() == 0 || candidatePos.getY() == 0 || candidatePos.getZ() == 0) && !candidatePos.equals(BlockPos.ZERO)).map(BlockPos::immutable).forEach(list::add));
        public static final int MAX_CURSOR_DECAY_DELAY = 1;
        private BlockPos pos;
        int charge;
        private int updateDelay;
        private int decayDelay;
        private @Nullable Set<Direction> facings;
        private static final Codec<Set<Direction>> DIRECTION_SET = Direction.CODEC.listOf().xmap(directions -> Sets.newEnumSet(directions, Direction.class), Lists::newArrayList);
        public static final Codec<ChargeCursor> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockPos.CODEC.fieldOf("pos")).forGetter(ChargeCursor::getPos), ((MapCodec)Codec.intRange(0, 1000).fieldOf("charge")).orElse(0).forGetter(ChargeCursor::getCharge), ((MapCodec)Codec.intRange(0, 1).fieldOf("decay_delay")).orElse(1).forGetter(ChargeCursor::getDecayDelay), ((MapCodec)Codec.intRange(0, Integer.MAX_VALUE).fieldOf("update_delay")).orElse(0).forGetter(cursor -> cursor.updateDelay), DIRECTION_SET.lenientOptionalFieldOf("facings").forGetter(cursor -> Optional.ofNullable(cursor.getFacingData()))).apply((Applicative<ChargeCursor, ?>)instance, ChargeCursor::new));
        private static transient /* synthetic */ String NFuDllAwEj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private ChargeCursor(BlockPos pos, int charge, int decayDelay, int updateDelay, Optional<Set<Direction>> facings) {
            this.pos = pos;
            this.charge = charge;
            this.decayDelay = decayDelay;
            this.updateDelay = updateDelay;
            this.facings = facings.orElse(null);
        }

        public ChargeCursor(BlockPos pos, int charge) {
            this(pos, charge, 1, 0, Optional.empty());
        }

        public BlockPos getPos() {
            return this.pos;
        }

        boolean isPosUnreasonable(BlockPos pos) {
            return this.pos.distChessboard(pos) > 1024;
        }

        public int getCharge() {
            return this.charge;
        }

        public int getDecayDelay() {
            return this.decayDelay;
        }

        public @Nullable Set<Direction> getFacingData() {
            return this.facings;
        }

        private boolean shouldUpdate(LevelAccessor level, BlockPos pos, boolean isWorldGeneration) {
            ServerLevel serverLevel;
            return this.charge > 0 && (isWorldGeneration || level instanceof ServerLevel && (serverLevel = (ServerLevel)level).shouldTickBlocksAt(pos));
        }

        public void update(LevelAccessor level, BlockPos pos, RandomSource random, SculkSpreader spreader, boolean shouldConvertBlocks) {
            if (this.shouldUpdate(level, pos, spreader.isWorldGeneration)) {
                if (this.updateDelay > 0) {
                    --this.updateDelay;
                } else {
                    BlockState blockState = level.getBlockState(this.pos);
                    SculkBehaviour blockBehaviour = ChargeCursor.getBlockBehaviour(blockState);
                    if (shouldConvertBlocks && blockBehaviour.attemptSpreadVein(level, this.pos, blockState, this.facings, spreader.isWorldGeneration())) {
                        if (blockBehaviour.canChangeBlockStateOnSpread()) {
                            blockState = level.getBlockState(this.pos);
                            blockBehaviour = ChargeCursor.getBlockBehaviour(blockState);
                        }
                        level.playSound(null, this.pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0f, 1.0f);
                    }
                    this.charge = blockBehaviour.attemptUseCharge(this, level, pos, random, spreader, shouldConvertBlocks);
                    if (this.charge <= 0) {
                        blockBehaviour.onDischarged(level, blockState, this.pos, random);
                    } else {
                        BlockPos validMovementPos = ChargeCursor.getValidMovementPos(level, this.pos, random);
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

        void mergeWith(ChargeCursor cursor) {
            this.charge += cursor.charge;
            cursor.charge = 0;
            this.updateDelay = Math.min(this.updateDelay, cursor.updateDelay);
        }

        private static SculkBehaviour getBlockBehaviour(BlockState state) {
            SculkBehaviour sculkBehaviour;
            Block block = state.getBlock();
            return block instanceof SculkBehaviour ? (sculkBehaviour = (SculkBehaviour)((Object)block)) : SculkBehaviour.DEFAULT;
        }

        private static List<Vec3i> getRandomizedNonCornerNeighbourOffsets(RandomSource random) {
            return Util.shuffledCopy(NON_CORNER_NEIGHBOURS, random);
        }

        private static @Nullable BlockPos getValidMovementPos(LevelAccessor level, BlockPos pos, RandomSource random) {
            BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
            BlockPos.MutableBlockPos mutableBlockPos1 = pos.mutable();
            for (Vec3i vec3i : ChargeCursor.getRandomizedNonCornerNeighbourOffsets(random)) {
                mutableBlockPos1.setWithOffset((Vec3i)pos, vec3i);
                BlockState blockState = level.getBlockState(mutableBlockPos1);
                if (!(blockState.getBlock() instanceof SculkBehaviour) || !ChargeCursor.isMovementUnobstructed(level, pos, mutableBlockPos1)) continue;
                mutableBlockPos.set(mutableBlockPos1);
                if (!SculkVeinBlock.hasSubstrateAccess(level, blockState, mutableBlockPos1)) continue;
                break;
            }
            return mutableBlockPos.equals(pos) ? null : mutableBlockPos;
        }

        private static boolean isMovementUnobstructed(LevelAccessor level, BlockPos fromPos, BlockPos toPos) {
            if (fromPos.distManhattan(toPos) == 1) {
                return true;
            }
            BlockPos blockPos = toPos.subtract(fromPos);
            Direction direction = Direction.fromAxisAndDirection(Direction.Axis.X, blockPos.getX() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            Direction direction1 = Direction.fromAxisAndDirection(Direction.Axis.Y, blockPos.getY() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            Direction direction2 = Direction.fromAxisAndDirection(Direction.Axis.Z, blockPos.getZ() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            if (blockPos.getX() == 0) {
                return ChargeCursor.isUnobstructed(level, fromPos, direction1) || ChargeCursor.isUnobstructed(level, fromPos, direction2);
            }
            return blockPos.getY() == 0 ? ChargeCursor.isUnobstructed(level, fromPos, direction) || ChargeCursor.isUnobstructed(level, fromPos, direction2) : ChargeCursor.isUnobstructed(level, fromPos, direction) || ChargeCursor.isUnobstructed(level, fromPos, direction1);
        }

        private static boolean isUnobstructed(LevelAccessor level, BlockPos pos, Direction direction) {
            BlockPos blockPos = pos.relative(direction);
            return !level.getBlockState(blockPos).isFaceSturdy(level, blockPos, direction.getOpposite());
        }
    }
}

