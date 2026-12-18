// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import net.minecraft.core.Direction;
import java.util.List;
import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import java.util.ArrayList;
import net.minecraft.world.level.block.Blocks;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.Iterator;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import java.util.Set;
import java.util.Arrays;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;

public abstract class StarLightEngine
{
    protected static final BlockState AIR_BLOCK_STATE;
    protected static final AxisDirection[] DIRECTIONS;
    protected static final AxisDirection[] AXIS_DIRECTIONS;
    protected static final AxisDirection[] ONLY_HORIZONTAL_DIRECTIONS;
    protected LevelChunkSection[] sectionCache;
    protected SWMRNibbleArray[] nibbleCache;
    protected boolean[] notifyUpdateCache;
    protected final ChunkAccess[] chunkCache;
    protected final boolean[][] emptinessMapCache;
    protected final BlockPos.MutableBlockPos lightEmissionPos;
    protected int encodeOffsetX;
    protected int encodeOffsetY;
    protected int encodeOffsetZ;
    protected int coordinateOffset;
    protected int chunkOffsetX;
    protected int chunkOffsetY;
    protected int chunkOffsetZ;
    protected int chunkIndexOffset;
    protected int chunkSectionIndexOffset;
    protected final boolean skylightPropagator;
    protected final int emittedLightMask;
    protected boolean isClientSide;
    protected Level world;
    protected int minLightSection;
    protected int maxLightSection;
    protected int minSection;
    protected int maxSection;
    protected final int[] chunkCheckDelayedUpdatesCenter;
    protected final int[] chunkCheckDelayedUpdatesNeighbour;
    protected static final long FLAG_WRITE_LEVEL = 2305843009213693952L;
    protected static final long FLAG_RECHECK_LEVEL = 4611686018427387904L;
    protected static final long FLAG_HAS_SIDED_TRANSPARENT_BLOCKS = Long.MIN_VALUE;
    protected long[] increaseQueue;
    protected int increaseQueueInitialLength;
    protected long[] decreaseQueue;
    protected int decreaseQueueInitialLength;
    protected static final AxisDirection[][] OLD_CHECK_DIRECTIONS;
    protected static final int ALL_DIRECTIONS_BITSET = 63;
    
    protected StarLightEngine(final boolean skylightPropagator) {
        this.chunkCache = new ChunkAccess[25];
        this.emptinessMapCache = new boolean[25][];
        this.lightEmissionPos = new BlockPos.MutableBlockPos();
        this.chunkCheckDelayedUpdatesCenter = new int[256];
        this.chunkCheckDelayedUpdatesNeighbour = new int[256];
        this.increaseQueue = new long[4096];
        this.decreaseQueue = new long[4096];
        this.skylightPropagator = skylightPropagator;
        this.emittedLightMask = (skylightPropagator ? 0 : 15);
    }
    
    public void setWorld(final Level world) {
        this.world = world;
        if (world != null) {
            this.isClientSide = world.isClientSide();
            this.minLightSection = WorldUtil.getMinLightSection(world);
            this.maxLightSection = WorldUtil.getMaxLightSection(world);
            this.minSection = WorldUtil.getMinSection(world);
            this.maxSection = WorldUtil.getMaxSection(world);
            final int minArraySize = 25 * (this.maxLightSection - this.minLightSection + 1 + 2);
            if (this.sectionCache == null || this.sectionCache.length < minArraySize) {
                this.sectionCache = new LevelChunkSection[minArraySize];
            }
            if (this.nibbleCache == null || this.nibbleCache.length < minArraySize) {
                this.nibbleCache = new SWMRNibbleArray[minArraySize];
            }
            if (this.notifyUpdateCache == null || this.notifyUpdateCache.length < minArraySize) {
                this.notifyUpdateCache = new boolean[minArraySize];
            }
        }
    }
    
    protected final void setupEncodeOffset(final int centerX, final int centerY, final int centerZ) {
        this.encodeOffsetX = 31 - centerX;
        this.encodeOffsetY = -(this.minLightSection - 1) << 4;
        this.encodeOffsetZ = 31 - centerZ;
        this.coordinateOffset = this.encodeOffsetX + (this.encodeOffsetZ << 6) + (this.encodeOffsetY << 12);
        this.chunkOffsetX = 2 - (centerX >> 4);
        this.chunkOffsetY = -(this.minLightSection - 1);
        this.chunkOffsetZ = 2 - (centerZ >> 4);
        this.chunkIndexOffset = this.chunkOffsetX + 5 * this.chunkOffsetZ;
        this.chunkSectionIndexOffset = this.chunkIndexOffset + 25 * this.chunkOffsetY;
    }
    
    protected final void setupCaches(final LightChunkGetter chunkProvider, final int centerX, final int centerY, final int centerZ, final boolean relaxed, final boolean tryToLoadChunksFor2Radius) {
        final int centerChunkX = centerX >> 4;
        final int centerChunkY = centerY >> 4;
        final int centerChunkZ = centerZ >> 4;
        this.setupEncodeOffset(centerChunkX * 16 + 7, centerChunkY * 16 + 7, centerChunkZ * 16 + 7);
        for (int radius = tryToLoadChunksFor2Radius ? 2 : 1, dz = -radius; dz <= radius; ++dz) {
            for (int dx = -radius; dx <= radius; ++dx) {
                final int cx = centerChunkX + dx;
                final int cz = centerChunkZ + dz;
                final boolean isTwoRadius = Math.max(Math.abs(dx), Math.abs(dz)) == 2;
                final ChunkAccess chunk = (ChunkAccess)chunkProvider.getChunkForLighting(cx, cz);
                if (chunk == null) {
                    if (!(relaxed | isTwoRadius)) {
                        throw new IllegalArgumentException("Trying to propagate light update before 1 radius neighbours ready");
                    }
                }
                else if (this.canUseChunk(chunk)) {
                    this.setChunkInCache(cx, cz, chunk);
                    this.setEmptinessMapCache(cx, cz, this.getEmptinessMap(chunk));
                    if (!isTwoRadius) {
                        this.setBlocksForChunkInCache(cx, cz, chunk.getSections());
                        this.setNibblesForChunkInCache(cx, cz, this.getNibblesOnChunk(chunk));
                    }
                }
            }
        }
    }
    
    protected final ChunkAccess getChunkInCache(final int chunkX, final int chunkZ) {
        return this.chunkCache[chunkX + 5 * chunkZ + this.chunkIndexOffset];
    }
    
    protected final void setChunkInCache(final int chunkX, final int chunkZ, final ChunkAccess chunk) {
        this.chunkCache[chunkX + 5 * chunkZ + this.chunkIndexOffset] = chunk;
    }
    
    protected final LevelChunkSection getChunkSection(final int chunkX, final int chunkY, final int chunkZ) {
        return this.sectionCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset];
    }
    
    protected final void setChunkSectionInCache(final int chunkX, final int chunkY, final int chunkZ, final LevelChunkSection section) {
        this.sectionCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset] = section;
    }
    
    protected final void setBlocksForChunkInCache(final int chunkX, final int chunkZ, final LevelChunkSection[] sections) {
        for (int cy = this.minLightSection; cy <= this.maxLightSection; ++cy) {
            this.setChunkSectionInCache(chunkX, cy, chunkZ, (sections == null) ? null : ((cy >= this.minSection && cy <= this.maxSection) ? sections[cy - this.minSection] : null));
        }
    }
    
    protected final SWMRNibbleArray getNibbleFromCache(final int chunkX, final int chunkY, final int chunkZ) {
        return this.nibbleCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset];
    }
    
    protected final SWMRNibbleArray[] getNibblesForChunkFromCache(final int chunkX, final int chunkZ) {
        final SWMRNibbleArray[] ret = new SWMRNibbleArray[this.maxLightSection - this.minLightSection + 1];
        for (int cy = this.minLightSection; cy <= this.maxLightSection; ++cy) {
            ret[cy - this.minLightSection] = this.nibbleCache[chunkX + 5 * chunkZ + cy * 25 + this.chunkSectionIndexOffset];
        }
        return ret;
    }
    
    protected final void setNibbleInCache(final int chunkX, final int chunkY, final int chunkZ, final SWMRNibbleArray nibble) {
        this.nibbleCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset] = nibble;
    }
    
    protected final void setNibblesForChunkInCache(final int chunkX, final int chunkZ, final SWMRNibbleArray[] nibbles) {
        for (int cy = this.minLightSection; cy <= this.maxLightSection; ++cy) {
            this.setNibbleInCache(chunkX, cy, chunkZ, (nibbles == null) ? null : nibbles[cy - this.minLightSection]);
        }
    }
    
    protected final void updateVisible(final LightChunkGetter lightAccess) {
        for (int index = 0, max = this.nibbleCache.length; index < max; ++index) {
            final SWMRNibbleArray nibble = this.nibbleCache[index];
            if (!this.notifyUpdateCache[index]) {
                if (nibble == null) {
                    continue;
                }
                if (!nibble.isDirty()) {
                    continue;
                }
            }
            final int chunkX = index % 5 - this.chunkOffsetX;
            final int chunkZ = index / 5 % 5 - this.chunkOffsetZ;
            final int ySections = this.maxSection - this.minSection + 1;
            final int chunkY = index / 25 % (ySections + 2 + 2) - this.chunkOffsetY;
            if ((nibble != null && nibble.updateVisible()) || this.notifyUpdateCache[index]) {
                lightAccess.onLightUpdate(this.skylightPropagator ? LightLayer.SKY : LightLayer.BLOCK, SectionPos.of(chunkX, chunkY, chunkZ));
            }
        }
    }
    
    protected final void destroyCaches() {
        Arrays.fill(this.sectionCache, null);
        Arrays.fill(this.nibbleCache, null);
        Arrays.fill(this.chunkCache, null);
        Arrays.fill(this.emptinessMapCache, null);
        if (this.isClientSide) {
            Arrays.fill(this.notifyUpdateCache, false);
        }
    }
    
    protected final BlockState getBlockState(final int worldX, final int worldY, final int worldZ) {
        final LevelChunkSection section = this.sectionCache[(worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset];
        if (section != null) {
            return section.hasOnlyAir() ? StarLightEngine.AIR_BLOCK_STATE : section.getBlockState(worldX & 0xF, worldY & 0xF, worldZ & 0xF);
        }
        return StarLightEngine.AIR_BLOCK_STATE;
    }
    
    protected final BlockState getBlockState(final int sectionIndex, final int localIndex) {
        final LevelChunkSection section = this.sectionCache[sectionIndex];
        if (section != null) {
            return section.hasOnlyAir() ? StarLightEngine.AIR_BLOCK_STATE : section.states.get(localIndex);
        }
        return StarLightEngine.AIR_BLOCK_STATE;
    }
    
    protected final int getLightLevel(final int worldX, final int worldY, final int worldZ) {
        final SWMRNibbleArray nibble = this.nibbleCache[(worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset];
        return (nibble == null) ? 0 : nibble.getUpdating((worldX & 0xF) | (worldZ & 0xF) << 4 | (worldY & 0xF) << 8);
    }
    
    protected final int getLightLevel(final int sectionIndex, final int localIndex) {
        final SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
        return (nibble == null) ? 0 : nibble.getUpdating(localIndex);
    }
    
    protected final void setLightLevel(final int worldX, final int worldY, final int worldZ, final int level) {
        final int sectionIndex = (worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset;
        final SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
        if (nibble != null) {
            nibble.set((worldX & 0xF) | (worldZ & 0xF) << 4 | (worldY & 0xF) << 8, level);
            if (this.isClientSide) {
                final int cx1 = worldX - 1 >> 4;
                final int cx2 = worldX + 1 >> 4;
                final int cy1 = worldY - 1 >> 4;
                final int cy2 = worldY + 1 >> 4;
                final int cz1 = worldZ - 1 >> 4;
                final int cz2 = worldZ + 1 >> 4;
                for (int x = cx1; x <= cx2; ++x) {
                    for (int y = cy1; y <= cy2; ++y) {
                        for (int z = cz1; z <= cz2; ++z) {
                            this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
                        }
                    }
                }
            }
        }
    }
    
    protected final void postLightUpdate(final int worldX, final int worldY, final int worldZ) {
        if (this.isClientSide) {
            final int cx1 = worldX - 1 >> 4;
            final int cx2 = worldX + 1 >> 4;
            final int cy1 = worldY - 1 >> 4;
            final int cy2 = worldY + 1 >> 4;
            final int cz1 = worldZ - 1 >> 4;
            final int cz2 = worldZ + 1 >> 4;
            for (int x = cx1; x <= cx2; ++x) {
                for (int y = cy1; y <= cy2; ++y) {
                    for (int z = cz1; z <= cz2; ++z) {
                        this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
                    }
                }
            }
        }
    }
    
    protected final void setLightLevel(final int sectionIndex, final int localIndex, final int worldX, final int worldY, final int worldZ, final int level) {
        final SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
        if (nibble != null) {
            nibble.set(localIndex, level);
            if (this.isClientSide) {
                final int cx1 = worldX - 1 >> 4;
                final int cx2 = worldX + 1 >> 4;
                final int cy1 = worldY - 1 >> 4;
                final int cy2 = worldY + 1 >> 4;
                final int cz1 = worldZ - 1 >> 4;
                final int cz2 = worldZ + 1 >> 4;
                for (int x = cx1; x <= cx2; ++x) {
                    for (int y = cy1; y <= cy2; ++y) {
                        for (int z = cz1; z <= cz2; ++z) {
                            this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
                        }
                    }
                }
            }
        }
    }
    
    protected final boolean[] getEmptinessMap(final int chunkX, final int chunkZ) {
        return this.emptinessMapCache[chunkX + 5 * chunkZ + this.chunkIndexOffset];
    }
    
    protected final void setEmptinessMapCache(final int chunkX, final int chunkZ, final boolean[] emptinessMap) {
        this.emptinessMapCache[chunkX + 5 * chunkZ + this.chunkIndexOffset] = emptinessMap;
    }
    
    public static SWMRNibbleArray[] getFilledEmptyLight(final LevelHeightAccessor world) {
        return getFilledEmptyLight(WorldUtil.getTotalLightSections(world));
    }
    
    private static SWMRNibbleArray[] getFilledEmptyLight(final int totalLightSections) {
        final SWMRNibbleArray[] ret = new SWMRNibbleArray[totalLightSections];
        for (int i = 0, len = ret.length; i < len; ++i) {
            ret[i] = new SWMRNibbleArray(null, true);
        }
        return ret;
    }
    
    protected abstract boolean[] getEmptinessMap(final ChunkAccess p0);
    
    protected abstract void setEmptinessMap(final ChunkAccess p0, final boolean[] p1);
    
    protected abstract SWMRNibbleArray[] getNibblesOnChunk(final ChunkAccess p0);
    
    protected abstract void setNibbles(final ChunkAccess p0, final SWMRNibbleArray[] p1);
    
    protected abstract boolean canUseChunk(final ChunkAccess p0);
    
    public final void blocksChangedInChunk(final LightChunkGetter lightAccess, final int chunkX, final int chunkZ, final Set<BlockPos> positions, final Boolean[] changedSections) {
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);
        try {
            final ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
            if (chunk == null) {
                return;
            }
            if (changedSections != null) {
                final boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, changedSections, false);
                if (ret != null) {
                    this.setEmptinessMap(chunk, ret);
                }
            }
            if (!positions.isEmpty()) {
                this.propagateBlockChanges(lightAccess, chunk, positions);
            }
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    protected abstract void propagateBlockChanges(final LightChunkGetter p0, final ChunkAccess p1, final Set<BlockPos> p2);
    
    protected abstract void checkBlock(final LightChunkGetter p0, final int p1, final int p2, final int p3);
    
    protected abstract int calculateLightValue(final LightChunkGetter p0, final int p1, final int p2, final int p3, final int p4);
    
    protected void checkChunkEdge(final LightChunkGetter lightAccess, final ChunkAccess chunk, final int chunkX, final int chunkY, final int chunkZ) {
        final SWMRNibbleArray currNibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (currNibble == null) {
            return;
        }
        for (final AxisDirection direction : StarLightEngine.ONLY_HORIZONTAL_DIRECTIONS) {
            final int neighbourOffX = direction.x;
            final int neighbourOffZ = direction.z;
            final SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(chunkX + neighbourOffX, chunkY, chunkZ + neighbourOffZ);
            if (neighbourNibble != null) {
                if (currNibble.isInitialisedUpdating() || neighbourNibble.isInitialisedUpdating()) {
                    int incX;
                    int incZ;
                    int startX;
                    int startZ;
                    if (neighbourOffX != 0) {
                        incX = 0;
                        incZ = 1;
                        if (direction.x < 0) {
                            startX = chunkX << 4;
                        }
                        else {
                            startX = (chunkX << 4 | 0xF);
                        }
                        startZ = chunkZ << 4;
                    }
                    else {
                        incX = 1;
                        incZ = 0;
                        if (neighbourOffZ < 0) {
                            startZ = chunkZ << 4;
                        }
                        else {
                            startZ = (chunkZ << 4 | 0xF);
                        }
                        startX = chunkX << 4;
                    }
                    int centerDelayedChecks = 0;
                    int neighbourDelayedChecks = 0;
                    for (int currY = chunkY << 4, maxY = currY | 0xF; currY <= maxY; ++currY) {
                        for (int i = 0, currX = startX, currZ = startZ; i < 16; ++i, currX += incX, currZ += incZ) {
                            final int neighbourX = currX + neighbourOffX;
                            final int neighbourZ = currZ + neighbourOffZ;
                            final int currentIndex = (currX & 0xF) | (currZ & 0xF) << 4 | (currY & 0xF) << 8;
                            final int currentLevel = currNibble.getUpdating(currentIndex);
                            final int neighbourIndex = (neighbourX & 0xF) | (neighbourZ & 0xF) << 4 | (currY & 0xF) << 8;
                            final int neighbourLevel = neighbourNibble.getUpdating(neighbourIndex);
                            if (this.calculateLightValue(lightAccess, currX, currY, currZ, currentLevel) != currentLevel) {
                                this.chunkCheckDelayedUpdatesCenter[centerDelayedChecks++] = currentIndex;
                            }
                            if (this.calculateLightValue(lightAccess, neighbourX, currY, neighbourZ, neighbourLevel) != neighbourLevel) {
                                this.chunkCheckDelayedUpdatesNeighbour[neighbourDelayedChecks++] = neighbourIndex;
                            }
                        }
                    }
                    final int currentChunkOffX = chunkX << 4;
                    final int currentChunkOffZ = chunkZ << 4;
                    final int neighbourChunkOffX = chunkX + direction.x << 4;
                    final int neighbourChunkOffZ = chunkZ + direction.z << 4;
                    final int chunkOffY = chunkY << 4;
                    for (int j = 0, len = Math.max(centerDelayedChecks, neighbourDelayedChecks); j < len; ++j) {
                        if (j < centerDelayedChecks) {
                            final int value = this.chunkCheckDelayedUpdatesCenter[j];
                            this.checkBlock(lightAccess, currentChunkOffX | (value & 0xF), chunkOffY | value >>> 8, currentChunkOffZ | (value >>> 4 & 0xF));
                        }
                        if (j < neighbourDelayedChecks) {
                            final int value = this.chunkCheckDelayedUpdatesNeighbour[j];
                            this.checkBlock(lightAccess, neighbourChunkOffX | (value & 0xF), chunkOffY | value >>> 8, neighbourChunkOffZ | (value >>> 4 & 0xF));
                        }
                    }
                }
            }
        }
    }
    
    protected void checkChunkEdges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final ShortCollection sections) {
        final ChunkPos chunkPos = chunk.getPos();
        final int chunkX = chunkPos.x;
        final int chunkZ = chunkPos.z;
        final ShortIterator iterator = sections.iterator();
        while (iterator.hasNext()) {
            this.checkChunkEdge(lightAccess, chunk, chunkX, iterator.nextShort(), chunkZ);
        }
        this.performLightDecrease(lightAccess);
    }
    
    protected void checkChunkEdges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final int fromSection, final int toSection) {
        final ChunkPos chunkPos = chunk.getPos();
        final int chunkX = chunkPos.x;
        final int chunkZ = chunkPos.z;
        for (int currSectionY = toSection; currSectionY >= fromSection; --currSectionY) {
            this.checkChunkEdge(lightAccess, chunk, chunkX, currSectionY, chunkZ);
        }
        this.performLightDecrease(lightAccess);
    }
    
    protected final void propagateNeighbourLevels(final LightChunkGetter lightAccess, final ChunkAccess chunk, final int fromSection, final int toSection) {
        final ChunkPos chunkPos = chunk.getPos();
        final int chunkX = chunkPos.x;
        final int chunkZ = chunkPos.z;
        for (int currSectionY = toSection; currSectionY >= fromSection; --currSectionY) {
            final SWMRNibbleArray currNibble = this.getNibbleFromCache(chunkX, currSectionY, chunkZ);
            if (currNibble != null) {
                for (final AxisDirection direction : StarLightEngine.ONLY_HORIZONTAL_DIRECTIONS) {
                    final int neighbourOffX = direction.x;
                    final int neighbourOffZ = direction.z;
                    final SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(chunkX + neighbourOffX, currSectionY, chunkZ + neighbourOffZ);
                    if (neighbourNibble != null) {
                        if (neighbourNibble.isInitialisedUpdating()) {
                            int incX;
                            int incZ;
                            int startX;
                            int startZ;
                            if (neighbourOffX != 0) {
                                incX = 0;
                                incZ = 1;
                                if (direction.x < 0) {
                                    startX = (chunkX << 4) - 1;
                                }
                                else {
                                    startX = (chunkX << 4) + 16;
                                }
                                startZ = chunkZ << 4;
                            }
                            else {
                                incX = 1;
                                incZ = 0;
                                if (neighbourOffZ < 0) {
                                    startZ = (chunkZ << 4) - 1;
                                }
                                else {
                                    startZ = (chunkZ << 4) + 16;
                                }
                                startX = chunkX << 4;
                            }
                            final long propagateDirection = 1L << direction.getOpposite().ordinal();
                            final int encodeOffset = this.coordinateOffset;
                            for (int currY = currSectionY << 4, maxY = currY | 0xF; currY <= maxY; ++currY) {
                                for (int i = 0, currX = startX, currZ = startZ; i < 16; ++i, currX += incX, currZ += incZ) {
                                    final int level = neighbourNibble.getUpdating((currX & 0xF) | (currZ & 0xF) << 4 | (currY & 0xF) << 8);
                                    if (level > 1) {
                                        this.appendToIncreaseQueue(((long)(currX + (currZ << 6) + (currY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)level & 0xFL) << 28 | propagateDirection << 32 | Long.MIN_VALUE);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public static Boolean[] getEmptySectionsForChunk(final ChunkAccess chunk) {
        final LevelChunkSection[] sections = chunk.getSections();
        final Boolean[] ret = new Boolean[sections.length];
        for (int i = 0; i < sections.length; ++i) {
            if (sections[i] == null || sections[i].hasOnlyAir()) {
                ret[i] = Boolean.TRUE;
            }
            else {
                ret[i] = Boolean.FALSE;
            }
        }
        return ret;
    }
    
    public final void forceHandleEmptySectionChanges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final Boolean[] emptinessChanges) {
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);
        try {
            this.setChunkInCache(chunkX, chunkZ, chunk);
            this.setBlocksForChunkInCache(chunkX, chunkZ, chunk.getSections());
            this.setNibblesForChunkInCache(chunkX, chunkZ, this.getNibblesOnChunk(chunk));
            this.setEmptinessMapCache(chunkX, chunkZ, this.getEmptinessMap(chunk));
            final boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptinessChanges, false);
            if (ret != null) {
                this.setEmptinessMap(chunk, ret);
            }
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    public final void handleEmptySectionChanges(final LightChunkGetter lightAccess, final int chunkX, final int chunkZ, final Boolean[] emptinessChanges) {
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);
        try {
            final ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
            if (chunk == null) {
                return;
            }
            final boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptinessChanges, false);
            if (ret != null) {
                this.setEmptinessMap(chunk, ret);
            }
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    protected abstract void initNibble(final int p0, final int p1, final int p2, final boolean p3, final boolean p4);
    
    protected abstract void setNibbleNull(final int p0, final int p1, final int p2);
    
    protected final boolean[] handleEmptySectionChanges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final Boolean[] emptinessChanges, final boolean unlit) {
        final Level world = (Level)lightAccess.getLevel();
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        boolean[] chunkEmptinessMap = this.getEmptinessMap(chunkX, chunkZ);
        boolean[] ret = null;
        final boolean needsInit = unlit || chunkEmptinessMap == null;
        if (needsInit) {
            this.setEmptinessMapCache(chunkX, chunkZ, ret = (chunkEmptinessMap = new boolean[WorldUtil.getTotalSections(world)]));
        }
        for (int sectionIndex = emptinessChanges.length - 1; sectionIndex >= 0; --sectionIndex) {
            Boolean valueBoxed = emptinessChanges[sectionIndex];
            if (valueBoxed == null) {
                if (!needsInit) {
                    continue;
                }
                final LevelChunkSection section = this.getChunkSection(chunkX, sectionIndex + this.minSection, chunkZ);
                valueBoxed = (emptinessChanges[sectionIndex] = ((section == null || section.hasOnlyAir()) ? Boolean.TRUE : Boolean.FALSE));
            }
            chunkEmptinessMap[sectionIndex] = valueBoxed;
        }
        for (int sectionIndex = emptinessChanges.length - 1; sectionIndex >= 0; --sectionIndex) {
            final Boolean valueBoxed = emptinessChanges[sectionIndex];
            final int sectionY = sectionIndex + this.minSection;
            if (valueBoxed != null) {
                final boolean empty = valueBoxed;
                if (!empty) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        for (int dx = -1; dx <= 1; ++dx) {
                            final boolean extrude = (dx | dz) != 0x0 || !unlit;
                            for (int dy = 1; dy >= -1; --dy) {
                                this.initNibble(dx + chunkX, dy + sectionY, dz + chunkZ, extrude, false);
                            }
                        }
                    }
                }
            }
        }
        for (int dz2 = -1; dz2 <= 1; ++dz2) {
            for (int dx2 = -1; dx2 <= 1; ++dx2) {
                boolean neighboursLoaded = true;
            Label_0399:
                for (int dz3 = -1; dz3 <= 1; ++dz3) {
                    for (int dx3 = -1; dx3 <= 1; ++dx3) {
                        if (this.getEmptinessMap(dx2 + dx3 + chunkX, dz2 + dz3 + chunkZ) == null) {
                            neighboursLoaded = false;
                            break Label_0399;
                        }
                    }
                }
                for (int sectionY2 = this.maxLightSection; sectionY2 >= this.minLightSection; --sectionY2) {
                    boolean allEmpty = true;
                Label_0579:
                    for (int dy2 = -1; dy2 <= 1; ++dy2) {
                        for (int dz4 = -1; dz4 <= 1; ++dz4) {
                            for (int dx4 = -1; dx4 <= 1; ++dx4) {
                                final int y = sectionY2 + dy2;
                                if (y >= this.minSection) {
                                    if (y <= this.maxSection) {
                                        final boolean[] emptinessMap = this.getEmptinessMap(dx2 + dx4 + chunkX, dz2 + dz4 + chunkZ);
                                        if (emptinessMap != null) {
                                            if (!emptinessMap[y - this.minSection]) {
                                                allEmpty = false;
                                                break Label_0579;
                                            }
                                        }
                                        else {
                                            final LevelChunkSection section2 = this.getChunkSection(dx2 + dx4 + chunkX, y, dz2 + dz4 + chunkZ);
                                            if (section2 != null && !section2.hasOnlyAir()) {
                                                allEmpty = false;
                                                break Label_0579;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (allEmpty & neighboursLoaded) {
                        this.setNibbleNull(dx2 + chunkX, sectionY2, dz2 + chunkZ);
                    }
                    else if (!allEmpty) {
                        final boolean extrude2 = (dx2 | dz2) != 0x0 || !unlit;
                        this.initNibble(dx2 + chunkX, sectionY2, dz2 + chunkZ, extrude2, false);
                    }
                }
            }
        }
        return ret;
    }
    
    public final void checkChunkEdges(final LightChunkGetter lightAccess, final int chunkX, final int chunkZ) {
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, false);
        try {
            final ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
            if (chunk == null) {
                return;
            }
            this.checkChunkEdges(lightAccess, chunk, this.minLightSection, this.maxLightSection);
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    public final void checkChunkEdges(final LightChunkGetter lightAccess, final int chunkX, final int chunkZ, final ShortCollection sections) {
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, false);
        try {
            final ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
            if (chunk == null) {
                return;
            }
            this.checkChunkEdges(lightAccess, chunk, sections);
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    protected abstract void lightChunk(final LightChunkGetter p0, final ChunkAccess p1, final boolean p2);
    
    public final void light(final LightChunkGetter lightAccess, final ChunkAccess chunk, final Boolean[] emptySections) {
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);
        try {
            final SWMRNibbleArray[] nibbles = getFilledEmptyLight(this.maxLightSection - this.minLightSection + 1);
            this.setChunkInCache(chunkX, chunkZ, chunk);
            this.setBlocksForChunkInCache(chunkX, chunkZ, chunk.getSections());
            this.setNibblesForChunkInCache(chunkX, chunkZ, nibbles);
            this.setEmptinessMapCache(chunkX, chunkZ, this.getEmptinessMap(chunk));
            final boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptySections, true);
            if (ret != null) {
                this.setEmptinessMap(chunk, ret);
            }
            this.lightChunk(lightAccess, chunk, true);
            this.setNibbles(chunk, nibbles);
            this.updateVisible(lightAccess);
        }
        finally {
            this.destroyCaches();
        }
    }
    
    public final void relightChunks(final LightChunkGetter lightAccess, final Set<ChunkPos> chunks, final Consumer<ChunkPos> chunkLightCallback, final IntConsumer onComplete) {
        final Long2ObjectOpenHashMap<SWMRNibbleArray[]> nibblesByChunk = new Long2ObjectOpenHashMap<SWMRNibbleArray[]>();
        final Long2ObjectOpenHashMap<boolean[]> emptinessMapByChunk = new Long2ObjectOpenHashMap<boolean[]>();
        final int[] neighbourLightOrder = { 0, 0, -1, 0, 0, -1, 1, 0, 0, 1, -1, 1, 1, 1, -1, -1, 1, -1 };
        int lightCalls = 0;
        for (final ChunkPos chunkPos : chunks) {
            final int chunkX = chunkPos.x;
            final int chunkZ = chunkPos.z;
            final ChunkAccess chunk = (ChunkAccess)lightAccess.getChunkForLighting(chunkX, chunkZ);
            if (chunk == null || !this.canUseChunk(chunk)) {
                throw new IllegalStateException();
            }
            for (int i = 0, len = neighbourLightOrder.length; i < len; i += 2) {
                final int dx = neighbourLightOrder[i];
                final int dz = neighbourLightOrder[i + 1];
                final int neighbourX = dx + chunkX;
                final int neighbourZ = dz + chunkZ;
                final ChunkAccess neighbour = (ChunkAccess)lightAccess.getChunkForLighting(neighbourX, neighbourZ);
                if (neighbour != null) {
                    if (this.canUseChunk(neighbour)) {
                        if (nibblesByChunk.get(CoordinateUtils.getChunkKey(neighbourX, neighbourZ)) == null) {
                            this.setupEncodeOffset(neighbourX * 16 + 7, 128, neighbourZ * 16 + 7);
                            try {
                                for (int dz2 = -1; dz2 <= 1; ++dz2) {
                                    for (int dx2 = -1; dx2 <= 1; ++dx2) {
                                        final int neighbourX2 = neighbourX + dx2;
                                        final int neighbourZ2 = neighbourZ + dz2;
                                        final long key = CoordinateUtils.getChunkKey(neighbourX2, neighbourZ2);
                                        final ChunkAccess neighbour2 = (ChunkAccess)lightAccess.getChunkForLighting(neighbourX2, neighbourZ2);
                                        if (neighbour2 != null) {
                                            if (this.canUseChunk(neighbour2)) {
                                                final SWMRNibbleArray[] nibbles = nibblesByChunk.get(key);
                                                if (nibbles != null) {
                                                    this.setChunkInCache(neighbourX2, neighbourZ2, neighbour2);
                                                    this.setBlocksForChunkInCache(neighbourX2, neighbourZ2, neighbour2.getSections());
                                                    this.setNibblesForChunkInCache(neighbourX2, neighbourZ2, nibbles);
                                                    this.setEmptinessMapCache(neighbourX2, neighbourZ2, emptinessMapByChunk.get(key));
                                                }
                                            }
                                        }
                                    }
                                }
                                final long key2 = CoordinateUtils.getChunkKey(neighbourX, neighbourZ);
                                final SWMRNibbleArray[] nibbles2 = getFilledEmptyLight(this.world);
                                nibblesByChunk.put(key2, nibbles2);
                                this.setChunkInCache(neighbourX, neighbourZ, neighbour);
                                this.setBlocksForChunkInCache(neighbourX, neighbourZ, neighbour.getSections());
                                this.setNibblesForChunkInCache(neighbourX, neighbourZ, nibbles2);
                                final boolean[] neighbourEmptiness = this.handleEmptySectionChanges(lightAccess, neighbour, getEmptySectionsForChunk(neighbour), true);
                                emptinessMapByChunk.put(key2, neighbourEmptiness);
                                if (chunks.contains(new ChunkPos(neighbourX, neighbourZ))) {
                                    this.setEmptinessMap(neighbour, neighbourEmptiness);
                                }
                                this.lightChunk(lightAccess, neighbour, false);
                            }
                            finally {
                                this.destroyCaches();
                            }
                        }
                    }
                }
            }
            final SWMRNibbleArray[] array;
            final SWMRNibbleArray[] nibbles3 = array = nibblesByChunk.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
            for (final SWMRNibbleArray nibble : array) {
                nibble.updateVisible();
            }
            this.setNibbles(chunk, nibbles3);
            for (int y = this.minLightSection; y <= this.maxLightSection; ++y) {
                lightAccess.onLightUpdate(this.skylightPropagator ? LightLayer.SKY : LightLayer.BLOCK, SectionPos.of(chunkX, y, chunkZ));
            }
            if (chunkLightCallback != null) {
                chunkLightCallback.accept(chunkPos);
            }
            ++lightCalls;
        }
        if (onComplete != null) {
            onComplete.accept(lightCalls);
        }
    }
    
    protected final long[] resizeIncreaseQueue() {
        return this.increaseQueue = Arrays.copyOf(this.increaseQueue, Math.max(4, this.increaseQueue.length + (this.increaseQueue.length >>> 1)));
    }
    
    protected final long[] resizeDecreaseQueue() {
        return this.decreaseQueue = Arrays.copyOf(this.decreaseQueue, Math.max(4, this.decreaseQueue.length + (this.decreaseQueue.length >>> 1)));
    }
    
    protected final void appendToIncreaseQueue(final long value) {
        final int idx = this.increaseQueueInitialLength++;
        long[] queue = this.increaseQueue;
        if (idx >= queue.length) {
            queue = this.resizeIncreaseQueue();
            queue[idx] = value;
        }
        else {
            queue[idx] = value;
        }
    }
    
    protected final void appendToDecreaseQueue(final long value) {
        final int idx = this.decreaseQueueInitialLength++;
        long[] queue = this.decreaseQueue;
        if (idx >= queue.length) {
            queue = this.resizeDecreaseQueue();
            queue[idx] = value;
        }
        else {
            queue[idx] = value;
        }
    }
    
    protected final void performLightIncrease(final LightChunkGetter lightAccess) {
        final BlockGetter world = lightAccess.getLevel();
        long[] queue = this.increaseQueue;
        int queueReadIndex = 0;
        int queueLength = this.increaseQueueInitialLength;
        this.increaseQueueInitialLength = 0;
        final int decodeOffsetX = -this.encodeOffsetX;
        final int decodeOffsetY = -this.encodeOffsetY;
        final int decodeOffsetZ = -this.encodeOffsetZ;
        final int encodeOffset = this.coordinateOffset;
        final int sectionOffset = this.chunkSectionIndexOffset;
        while (queueReadIndex < queueLength) {
            final long queueValue = queue[queueReadIndex++];
            final int posX = ((int)queueValue & 0x3F) + decodeOffsetX;
            final int posZ = ((int)queueValue >>> 6 & 0x3F) + decodeOffsetZ;
            final int posY = ((int)queueValue >>> 12 & 0xFFFF) + decodeOffsetY;
            final int propagatedLightLevel = (int)(queueValue >>> 28 & 0xFL);
            final AxisDirection[] checkDirections = StarLightEngine.OLD_CHECK_DIRECTIONS[(int)(queueValue >>> 32 & 0x3FL)];
            if ((queueValue & 0x4000000000000000L) != 0x0L) {
                if (this.getLightLevel(posX, posY, posZ) != propagatedLightLevel) {
                    continue;
                }
            }
            else if ((queueValue & 0x2000000000000000L) != 0x0L) {
                this.setLightLevel(posX, posY, posZ, propagatedLightLevel);
            }
            if ((queueValue & Long.MIN_VALUE) == 0x0L) {
                for (final AxisDirection propagate : checkDirections) {
                    final int offX = posX + propagate.x;
                    final int offY = posY + propagate.y;
                    final int offZ = posZ + propagate.z;
                    final int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
                    final int localIndex = (offX & 0xF) | (offZ & 0xF) << 4 | (offY & 0xF) << 8;
                    final SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
                    Label_0532: {
                        if (currentNibble != null) {
                            final int currentLevel;
                            if ((currentLevel = currentNibble.getUpdating(localIndex)) < propagatedLightLevel - 1) {
                                final BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                                if (blockState != null) {
                                    long flags = 0L;
                                    if (blockState.starlight$isConditionallyFullOpaque()) {
                                        final VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                                        if (Shapes.faceShapeOccludes(Shapes.empty(), cullingFace)) {
                                            break Label_0532;
                                        }
                                        flags |= Long.MIN_VALUE;
                                    }
                                    final int opacity = blockState.getLightBlock();
                                    final int targetLevel = propagatedLightLevel - Math.max(1, opacity);
                                    if (targetLevel > currentLevel) {
                                        currentNibble.set(localIndex, targetLevel);
                                        this.postLightUpdate(offX, offY, offZ);
                                        if (targetLevel > 1) {
                                            if (queueLength >= queue.length) {
                                                queue = this.resizeIncreaseQueue();
                                            }
                                            queue[queueLength++] = (((long)(offX + (offZ << 6) + (offY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)targetLevel & 0xFL) << 28 | propagate.everythingButTheOppositeDirection << 32 | flags);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else {
                final BlockState fromBlock = this.getBlockState(posX, posY, posZ);
                for (final AxisDirection propagate2 : checkDirections) {
                    final int offX2 = posX + propagate2.x;
                    final int offY2 = posY + propagate2.y;
                    final int offZ2 = posZ + propagate2.z;
                    final VoxelShape fromShape = fromBlock.starlight$isConditionallyFullOpaque() ? fromBlock.getFaceOcclusionShape(propagate2.nms) : Shapes.empty();
                    Label_0928: {
                        if (fromShape == Shapes.empty() || !Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
                            final int sectionIndex2 = (offX2 >> 4) + 5 * (offZ2 >> 4) + 25 * (offY2 >> 4) + sectionOffset;
                            final int localIndex2 = (offX2 & 0xF) | (offZ2 & 0xF) << 4 | (offY2 & 0xF) << 8;
                            final SWMRNibbleArray currentNibble2 = this.nibbleCache[sectionIndex2];
                            if (currentNibble2 != null) {
                                final int currentLevel2;
                                if ((currentLevel2 = currentNibble2.getUpdating(localIndex2)) < propagatedLightLevel - 1) {
                                    final BlockState blockState2 = this.getBlockState(sectionIndex2, localIndex2);
                                    if (blockState2 != null) {
                                        long flags2 = 0L;
                                        if (blockState2.starlight$isConditionallyFullOpaque()) {
                                            final VoxelShape cullingFace2 = blockState2.getFaceOcclusionShape(propagate2.getOpposite().nms);
                                            if (Shapes.faceShapeOccludes(fromShape, cullingFace2)) {
                                                break Label_0928;
                                            }
                                            flags2 |= Long.MIN_VALUE;
                                        }
                                        final int opacity2 = blockState2.getLightBlock();
                                        final int targetLevel2 = propagatedLightLevel - Math.max(1, opacity2);
                                        if (targetLevel2 > currentLevel2) {
                                            currentNibble2.set(localIndex2, targetLevel2);
                                            this.postLightUpdate(offX2, offY2, offZ2);
                                            if (targetLevel2 > 1) {
                                                if (queueLength >= queue.length) {
                                                    queue = this.resizeIncreaseQueue();
                                                }
                                                queue[queueLength++] = (((long)(offX2 + (offZ2 << 6) + (offY2 << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)targetLevel2 & 0xFL) << 28 | propagate2.everythingButTheOppositeDirection << 32 | flags2);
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
    
    protected final void performLightDecrease(final LightChunkGetter lightAccess) {
        final BlockGetter world = lightAccess.getLevel();
        long[] queue = this.decreaseQueue;
        long[] increaseQueue = this.increaseQueue;
        int queueReadIndex = 0;
        int queueLength = this.decreaseQueueInitialLength;
        this.decreaseQueueInitialLength = 0;
        int increaseQueueLength = this.increaseQueueInitialLength;
        final int decodeOffsetX = -this.encodeOffsetX;
        final int decodeOffsetY = -this.encodeOffsetY;
        final int decodeOffsetZ = -this.encodeOffsetZ;
        final int encodeOffset = this.coordinateOffset;
        final int sectionOffset = this.chunkSectionIndexOffset;
        final int emittedMask = this.emittedLightMask;
        final PlatformHooks platformHooks = PlatformHooks.get();
        while (queueReadIndex < queueLength) {
            final long queueValue = queue[queueReadIndex++];
            final int posX = ((int)queueValue & 0x3F) + decodeOffsetX;
            final int posZ = ((int)queueValue >>> 6 & 0x3F) + decodeOffsetZ;
            final int posY = ((int)queueValue >>> 12 & 0xFFFF) + decodeOffsetY;
            final int propagatedLightLevel = (int)(queueValue >>> 28 & 0xFL);
            final AxisDirection[] checkDirections = StarLightEngine.OLD_CHECK_DIRECTIONS[(int)(queueValue >>> 32 & 0x3FL)];
            if ((queueValue & Long.MIN_VALUE) == 0x0L) {
                for (final AxisDirection propagate : checkDirections) {
                    final int offX = posX + propagate.x;
                    final int offY = posY + propagate.y;
                    final int offZ = posZ + propagate.z;
                    final int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
                    final int localIndex = (offX & 0xF) | (offZ & 0xF) << 4 | (offY & 0xF) << 8;
                    final SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
                    Label_0671: {
                        if (currentNibble != null) {
                            final int lightLevel;
                            if ((lightLevel = currentNibble.getUpdating(localIndex)) != 0) {
                                final BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                                if (blockState != null) {
                                    this.lightEmissionPos.set(offX, offY, offZ);
                                    long flags = 0L;
                                    if (blockState.starlight$isConditionallyFullOpaque()) {
                                        final VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                                        if (Shapes.faceShapeOccludes(Shapes.empty(), cullingFace)) {
                                            break Label_0671;
                                        }
                                        flags |= Long.MIN_VALUE;
                                    }
                                    final int opacity = blockState.getLightBlock();
                                    final int targetLevel = Math.max(0, propagatedLightLevel - Math.max(1, opacity));
                                    if (lightLevel > targetLevel) {
                                        if (increaseQueueLength >= increaseQueue.length) {
                                            increaseQueue = this.resizeIncreaseQueue();
                                        }
                                        increaseQueue[increaseQueueLength++] = (((long)(offX + (offZ << 6) + (offY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)lightLevel & 0xFL) << 28 | 0x3F00000000L | (0x4000000000000000L | flags));
                                    }
                                    else {
                                        final int emittedLight = platformHooks.getLightEmission(blockState, world, this.lightEmissionPos) & emittedMask;
                                        if (emittedLight != 0) {
                                            if (increaseQueueLength >= increaseQueue.length) {
                                                increaseQueue = this.resizeIncreaseQueue();
                                            }
                                            increaseQueue[increaseQueueLength++] = (((long)(offX + (offZ << 6) + (offY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)emittedLight & 0xFL) << 28 | 0x3F00000000L | (flags | 0x2000000000000000L));
                                        }
                                        currentNibble.set(localIndex, 0);
                                        this.postLightUpdate(offX, offY, offZ);
                                        if (targetLevel > 0) {
                                            if (queueLength >= queue.length) {
                                                queue = this.resizeDecreaseQueue();
                                            }
                                            queue[queueLength++] = (((long)(offX + (offZ << 6) + (offY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)targetLevel & 0xFL) << 28 | propagate.everythingButTheOppositeDirection << 32 | flags);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else {
                final BlockState fromBlock = this.getBlockState(posX, posY, posZ);
                for (final AxisDirection propagate2 : checkDirections) {
                    final int offX2 = posX + propagate2.x;
                    final int offY2 = posY + propagate2.y;
                    final int offZ2 = posZ + propagate2.z;
                    final int sectionIndex2 = (offX2 >> 4) + 5 * (offZ2 >> 4) + 25 * (offY2 >> 4) + sectionOffset;
                    final int localIndex2 = (offX2 & 0xF) | (offZ2 & 0xF) << 4 | (offY2 & 0xF) << 8;
                    final VoxelShape fromShape = fromBlock.starlight$isConditionallyFullOpaque() ? fromBlock.getFaceOcclusionShape(propagate2.nms) : Shapes.empty();
                    Label_1235: {
                        if (fromShape == Shapes.empty() || !Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
                            final SWMRNibbleArray currentNibble2 = this.nibbleCache[sectionIndex2];
                            if (currentNibble2 != null) {
                                final int lightLevel2;
                                if ((lightLevel2 = currentNibble2.getUpdating(localIndex2)) != 0) {
                                    final BlockState blockState2 = this.getBlockState(sectionIndex2, localIndex2);
                                    if (blockState2 != null) {
                                        this.lightEmissionPos.set(offX2, offY2, offZ2);
                                        long flags2 = 0L;
                                        if (blockState2.starlight$isConditionallyFullOpaque()) {
                                            final VoxelShape cullingFace2 = blockState2.getFaceOcclusionShape(propagate2.getOpposite().nms);
                                            if (Shapes.faceShapeOccludes(fromShape, cullingFace2)) {
                                                break Label_1235;
                                            }
                                            flags2 |= Long.MIN_VALUE;
                                        }
                                        final int opacity2 = blockState2.getLightBlock();
                                        final int targetLevel2 = Math.max(0, propagatedLightLevel - Math.max(1, opacity2));
                                        if (lightLevel2 > targetLevel2) {
                                            if (increaseQueueLength >= increaseQueue.length) {
                                                increaseQueue = this.resizeIncreaseQueue();
                                            }
                                            increaseQueue[increaseQueueLength++] = (((long)(offX2 + (offZ2 << 6) + (offY2 << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)lightLevel2 & 0xFL) << 28 | 0x3F00000000L | (0x4000000000000000L | flags2));
                                        }
                                        else {
                                            final int emittedLight2 = platformHooks.getLightEmission(blockState2, world, this.lightEmissionPos) & emittedMask;
                                            if (emittedLight2 != 0) {
                                                if (increaseQueueLength >= increaseQueue.length) {
                                                    increaseQueue = this.resizeIncreaseQueue();
                                                }
                                                increaseQueue[increaseQueueLength++] = (((long)(offX2 + (offZ2 << 6) + (offY2 << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)emittedLight2 & 0xFL) << 28 | 0x3F00000000L | (flags2 | 0x2000000000000000L));
                                            }
                                            currentNibble2.set(localIndex2, 0);
                                            this.postLightUpdate(offX2, offY2, offZ2);
                                            if (targetLevel2 > 0) {
                                                if (queueLength >= queue.length) {
                                                    queue = this.resizeDecreaseQueue();
                                                }
                                                queue[queueLength++] = (((long)(offX2 + (offZ2 << 6) + (offY2 << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)targetLevel2 & 0xFL) << 28 | propagate2.everythingButTheOppositeDirection << 32 | flags2);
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
        this.increaseQueueInitialLength = increaseQueueLength;
        this.performLightIncrease(lightAccess);
    }
    
    static {
        AIR_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        DIRECTIONS = AxisDirection.values();
        AXIS_DIRECTIONS = StarLightEngine.DIRECTIONS;
        ONLY_HORIZONTAL_DIRECTIONS = new AxisDirection[] { AxisDirection.POSITIVE_X, AxisDirection.NEGATIVE_X, AxisDirection.POSITIVE_Z, AxisDirection.NEGATIVE_Z };
        OLD_CHECK_DIRECTIONS = new AxisDirection[64][];
        for (int i = 0; i < StarLightEngine.OLD_CHECK_DIRECTIONS.length; ++i) {
            final List<AxisDirection> directions = new ArrayList<AxisDirection>();
            for (int bitset = i, len = Integer.bitCount(i), index = 0; index < len; ++index, bitset ^= IntegerUtil.getTrailingBit(bitset)) {
                directions.add(StarLightEngine.AXIS_DIRECTIONS[IntegerUtil.trailingZeros(bitset)]);
            }
            StarLightEngine.OLD_CHECK_DIRECTIONS[i] = directions.toArray(new AxisDirection[0]);
        }
    }
    
    protected enum AxisDirection
    {
        POSITIVE_X(1, 0, 0, Direction.EAST), 
        NEGATIVE_X(-1, 0, 0, Direction.WEST), 
        POSITIVE_Z(0, 0, 1, Direction.SOUTH), 
        NEGATIVE_Z(0, 0, -1, Direction.NORTH), 
        POSITIVE_Y(0, 1, 0, Direction.UP), 
        NEGATIVE_Y(0, -1, 0, Direction.DOWN);
        
        protected AxisDirection opposite;
        public final int x;
        public final int y;
        public final int z;
        public final Direction nms;
        public final long everythingButThisDirection;
        public final long everythingButTheOppositeDirection;
        
        private AxisDirection(final int x, final int y, final int z, final Direction nms) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.nms = nms;
            this.everythingButThisDirection = (0x3F ^ 1 << this.ordinal());
            this.everythingButTheOppositeDirection = (0x3F ^ 1 << (this.ordinal() ^ 0x1));
        }
        
        public AxisDirection getOpposite() {
            return this.opposite;
        }
        
        static {
            AxisDirection.POSITIVE_X.opposite = AxisDirection.NEGATIVE_X;
            AxisDirection.NEGATIVE_X.opposite = AxisDirection.POSITIVE_X;
            AxisDirection.POSITIVE_Z.opposite = AxisDirection.NEGATIVE_Z;
            AxisDirection.NEGATIVE_Z.opposite = AxisDirection.POSITIVE_Z;
            AxisDirection.POSITIVE_Y.opposite = AxisDirection.NEGATIVE_Y;
            AxisDirection.NEGATIVE_Y.opposite = AxisDirection.POSITIVE_Y;
        }
    }
}
