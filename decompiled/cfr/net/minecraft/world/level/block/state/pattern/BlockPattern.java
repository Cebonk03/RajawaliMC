/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state.pattern;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.universeprojects.util.BlockSearch;
import java.util.function.Predicate;
import net.minecraft.core.BlockBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jspecify.annotations.Nullable;

public class BlockPattern {
    private final Predicate<BlockInWorld>[][][] pattern;
    private final int depth;
    private final int height;
    private final int width;
    private Block requiredBlock;
    private int requiredBlockCount;
    private static transient /* synthetic */ String PhgjjTOUTV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void setRequiredBlock(Block requiredBlock, int count) {
        this.requiredBlock = requiredBlock;
        this.requiredBlockCount = count;
    }

    public BlockPattern(Predicate<BlockInWorld>[][][] pattern) {
        this.pattern = pattern;
        this.depth = pattern.length;
        if (this.depth > 0) {
            this.height = pattern[0].length;
            this.width = this.height > 0 ? pattern[0][0].length : 0;
        } else {
            this.height = 0;
            this.width = 0;
        }
    }

    public int getDepth() {
        return this.depth;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    @VisibleForTesting
    public Predicate<BlockInWorld>[][][] getPattern() {
        return this.pattern;
    }

    @VisibleForTesting
    public @Nullable BlockPatternMatch matches(LevelReader level, BlockPos pos, Direction finger, Direction thumb) {
        LoadingCache<BlockPos, BlockInWorld> loadingCache = BlockPattern.createLevelCache(level, false);
        return this.matches(pos, finger, thumb, loadingCache);
    }

    private @Nullable BlockPatternMatch matches(BlockPos pos, Direction finger, Direction thumb, LoadingCache<BlockPos, BlockInWorld> cache) {
        for (int i = 0; i < this.width; ++i) {
            for (int i1 = 0; i1 < this.height; ++i1) {
                for (int i2 = 0; i2 < this.depth; ++i2) {
                    if (this.pattern[i2][i1][i].test(cache.getUnchecked(BlockPattern.translateAndRotate(pos, finger, thumb, i, i1, i2)))) continue;
                    return null;
                }
            }
        }
        return new BlockPatternMatch(pos, finger, thumb, cache, this.width, this.height, this.depth);
    }

    public @Nullable BlockPatternMatch find(LevelReader level, BlockPos pos) {
        BlockBox searchBox;
        LoadingCache<BlockPos, BlockInWorld> loadingCache = BlockPattern.createLevelCache(level, false);
        int max = Math.max(Math.max(this.width, this.height), this.depth);
        BlockPos offset = pos.offset(max - 1, max - 1, max - 1);
        if (this.requiredBlock != null && !BlockSearch.hasAtLeast(level, searchBox = BlockBox.of(offset.offset(-max, -max, -max), offset.offset(2 * max - 1, 2 * max - 1, 2 * max - 1)), this.requiredBlock, this.requiredBlockCount)) {
            return null;
        }
        for (BlockPos blockPos : BlockPos.betweenClosed(pos, offset)) {
            for (Direction direction : Direction.values()) {
                for (Direction direction1 : Direction.values()) {
                    BlockPatternMatch blockPatternMatch;
                    if (direction1 == direction || direction1 == direction.getOpposite() || (blockPatternMatch = this.matches(blockPos, direction, direction1, loadingCache)) == null) continue;
                    return blockPatternMatch;
                }
            }
        }
        return null;
    }

    public static LoadingCache<BlockPos, BlockInWorld> createLevelCache(LevelReader level, boolean forceLoad) {
        return CacheBuilder.newBuilder().build(new BlockCacheLoader(level, forceLoad));
    }

    protected static BlockPos translateAndRotate(BlockPos pos, Direction finger, Direction thumb, int palmOffset, int thumbOffset, int fingerOffset) {
        if (finger != thumb && finger != thumb.getOpposite()) {
            Vec3i vec3i = new Vec3i(finger.getStepX(), finger.getStepY(), finger.getStepZ());
            Vec3i vec3i1 = new Vec3i(thumb.getStepX(), thumb.getStepY(), thumb.getStepZ());
            Vec3i vec3i2 = vec3i.cross(vec3i1);
            return pos.offset(vec3i1.getX() * -thumbOffset + vec3i2.getX() * palmOffset + vec3i.getX() * fingerOffset, vec3i1.getY() * -thumbOffset + vec3i2.getY() * palmOffset + vec3i.getY() * fingerOffset, vec3i1.getZ() * -thumbOffset + vec3i2.getZ() * palmOffset + vec3i.getZ() * fingerOffset);
        }
        throw new IllegalArgumentException("Invalid forwards & up combination");
    }

    public static class BlockPatternMatch {
        private final BlockPos frontTopLeft;
        private final Direction forwards;
        private final Direction up;
        private final LoadingCache<BlockPos, BlockInWorld> cache;
        private final int width;
        private final int height;
        private final int depth;
        private static transient /* synthetic */ String UemXbpjCLB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public BlockPatternMatch(BlockPos frontTopLeft, Direction forwards, Direction up, LoadingCache<BlockPos, BlockInWorld> cache, int width, int height, int depth) {
            this.frontTopLeft = frontTopLeft;
            this.forwards = forwards;
            this.up = up;
            this.cache = cache;
            this.width = width;
            this.height = height;
            this.depth = depth;
        }

        public BlockPos getFrontTopLeft() {
            return this.frontTopLeft;
        }

        public Direction getForwards() {
            return this.forwards;
        }

        public Direction getUp() {
            return this.up;
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }

        public int getDepth() {
            return this.depth;
        }

        public BlockInWorld getBlock(int palmOffset, int thumbOffset, int fingerOffset) {
            return this.cache.getUnchecked(BlockPattern.translateAndRotate(this.frontTopLeft, this.getForwards(), this.getUp(), palmOffset, thumbOffset, fingerOffset));
        }

        public String toString() {
            return MoreObjects.toStringHelper(this).add("up", this.up).add("forwards", this.forwards).add("frontTopLeft", this.frontTopLeft).toString();
        }
    }

    static class BlockCacheLoader
    extends CacheLoader<BlockPos, BlockInWorld> {
        private final LevelReader level;
        private final boolean loadChunks;
        private static transient /* synthetic */ String QBQijdfTKV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public BlockCacheLoader(LevelReader level, boolean loadChunks) {
            this.level = level;
            this.loadChunks = loadChunks;
        }

        @Override
        public BlockInWorld load(BlockPos pos) {
            return new BlockInWorld(this.level, pos, this.loadChunks);
        }
    }
}

