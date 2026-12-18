// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.pattern;

import com.google.common.base.MoreObjects;
import net.minecraft.core.Vec3i;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.CacheBuilder;
import java.util.Iterator;
import com.universeprojects.util.BlockSearch;
import net.minecraft.core.BlockBox;
import com.google.common.cache.LoadingCache;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.block.Block;
import java.util.function.Predicate;

public class BlockPattern
{
    private final Predicate<BlockInWorld>[][][] pattern;
    private final int depth;
    private final int height;
    private final int width;
    private Block requiredBlock;
    private int requiredBlockCount;
    
    public void setRequiredBlock(final Block requiredBlock, final int count) {
        this.requiredBlock = requiredBlock;
        this.requiredBlockCount = count;
    }
    
    public BlockPattern(final Predicate<BlockInWorld>[][][] pattern) {
        this.pattern = pattern;
        this.depth = pattern.length;
        if (this.depth > 0) {
            this.height = pattern[0].length;
            if (this.height > 0) {
                this.width = pattern[0][0].length;
            }
            else {
                this.width = 0;
            }
        }
        else {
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
    public BlockPatternMatch matches(final LevelReader level, final BlockPos pos, final Direction finger, final Direction thumb) {
        final LoadingCache<BlockPos, BlockInWorld> loadingCache = createLevelCache(level, false);
        return this.matches(pos, finger, thumb, loadingCache);
    }
    
    private BlockPatternMatch matches(final BlockPos pos, final Direction finger, final Direction thumb, final LoadingCache<BlockPos, BlockInWorld> cache) {
        for (int i = 0; i < this.width; ++i) {
            for (int i2 = 0; i2 < this.height; ++i2) {
                for (int i3 = 0; i3 < this.depth; ++i3) {
                    if (!this.pattern[i3][i2][i].test(cache.getUnchecked(translateAndRotate(pos, finger, thumb, i, i2, i3)))) {
                        return null;
                    }
                }
            }
        }
        return new BlockPatternMatch(pos, finger, thumb, cache, this.width, this.height, this.depth);
    }
    
    public BlockPatternMatch find(final LevelReader level, final BlockPos pos) {
        final LoadingCache<BlockPos, BlockInWorld> loadingCache = createLevelCache(level, false);
        final int max = Math.max(Math.max(this.width, this.height), this.depth);
        final BlockPos offset = pos.offset(max - 1, max - 1, max - 1);
        if (this.requiredBlock != null) {
            final BlockBox searchBox = BlockBox.of(offset.offset(-max, -max, -max), offset.offset(2 * max - 1, 2 * max - 1, 2 * max - 1));
            if (!BlockSearch.hasAtLeast(level, searchBox, this.requiredBlock, this.requiredBlockCount)) {
                return null;
            }
        }
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos, offset)) {
            for (final Direction direction : Direction.values()) {
                for (final Direction direction2 : Direction.values()) {
                    if (direction2 != direction && direction2 != direction.getOpposite()) {
                        final BlockPatternMatch blockPatternMatch = this.matches(blockPos, direction, direction2, loadingCache);
                        if (blockPatternMatch != null) {
                            return blockPatternMatch;
                        }
                    }
                }
            }
        }
        return null;
    }
    
    public static LoadingCache<BlockPos, BlockInWorld> createLevelCache(final LevelReader level, final boolean forceLoad) {
        return CacheBuilder.newBuilder().build((CacheLoader<? super BlockPos, BlockInWorld>)new BlockCacheLoader(level, forceLoad));
    }
    
    protected static BlockPos translateAndRotate(final BlockPos pos, final Direction finger, final Direction thumb, final int palmOffset, final int thumbOffset, final int fingerOffset) {
        if (finger != thumb && finger != thumb.getOpposite()) {
            final Vec3i vec3i = new Vec3i(finger.getStepX(), finger.getStepY(), finger.getStepZ());
            final Vec3i vec3i2 = new Vec3i(thumb.getStepX(), thumb.getStepY(), thumb.getStepZ());
            final Vec3i vec3i3 = vec3i.cross(vec3i2);
            return pos.offset(vec3i2.getX() * -thumbOffset + vec3i3.getX() * palmOffset + vec3i.getX() * fingerOffset, vec3i2.getY() * -thumbOffset + vec3i3.getY() * palmOffset + vec3i.getY() * fingerOffset, vec3i2.getZ() * -thumbOffset + vec3i3.getZ() * palmOffset + vec3i.getZ() * fingerOffset);
        }
        throw new IllegalArgumentException("Invalid forwards & up combination");
    }
    
    static class BlockCacheLoader extends CacheLoader<BlockPos, BlockInWorld>
    {
        private final LevelReader level;
        private final boolean loadChunks;
        
        public BlockCacheLoader(final LevelReader level, final boolean loadChunks) {
            this.level = level;
            this.loadChunks = loadChunks;
        }
        
        @Override
        public BlockInWorld load(final BlockPos pos) {
            return new BlockInWorld(this.level, pos, this.loadChunks);
        }
    }
    
    public static class BlockPatternMatch
    {
        private final BlockPos frontTopLeft;
        private final Direction forwards;
        private final Direction up;
        private final LoadingCache<BlockPos, BlockInWorld> cache;
        private final int width;
        private final int height;
        private final int depth;
        
        public BlockPatternMatch(final BlockPos frontTopLeft, final Direction forwards, final Direction up, final LoadingCache<BlockPos, BlockInWorld> cache, final int width, final int height, final int depth) {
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
        
        public BlockInWorld getBlock(final int palmOffset, final int thumbOffset, final int fingerOffset) {
            return this.cache.getUnchecked(BlockPattern.translateAndRotate(this.frontTopLeft, this.getForwards(), this.getUp(), palmOffset, thumbOffset, fingerOffset));
        }
        
        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this).add("up", (Object)this.up).add("forwards", (Object)this.forwards).add("frontTopLeft", (Object)this.frontTopLeft).toString();
        }
    }
}
