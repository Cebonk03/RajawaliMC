// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import net.minecraft.world.level.ChunkPos;
import java.util.Iterator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import java.util.Set;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.Level;
import java.util.Arrays;

public final class SkyStarLightEngine extends StarLightEngine
{
    protected final int[] heightMapBlockChange;
    protected boolean[] nullPropagationCheckCache;
    
    public SkyStarLightEngine() {
        super(true);
        Arrays.fill(this.heightMapBlockChange = new int[256], Integer.MIN_VALUE);
    }
    
    @Override
    public void setWorld(final Level world) {
        super.setWorld(world);
        if (world != null) {
            final int minArraySize = WorldUtil.getTotalLightSections(world);
            if (this.nullPropagationCheckCache == null || this.nullPropagationCheckCache.length < minArraySize) {
                this.nullPropagationCheckCache = new boolean[minArraySize];
            }
        }
    }
    
    @Override
    protected void initNibble(final int chunkX, final int chunkY, final int chunkZ, final boolean extrude, final boolean initRemovedNibbles) {
        if (chunkY < super.minLightSection || chunkY > super.maxLightSection || this.getChunkInCache(chunkX, chunkZ) == null) {
            return;
        }
        SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (nibble == null) {
            if (!initRemovedNibbles) {
                throw new IllegalStateException();
            }
            this.setNibbleInCache(chunkX, chunkY, chunkZ, nibble = new SWMRNibbleArray(null, true));
        }
        this.initNibble(nibble, chunkX, chunkY, chunkZ, extrude);
    }
    
    @Override
    protected void setNibbleNull(final int chunkX, final int chunkY, final int chunkZ) {
        final SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (nibble != null) {
            nibble.setNull();
        }
    }
    
    protected final void initNibble(final SWMRNibbleArray currNibble, final int chunkX, final int chunkY, final int chunkZ, final boolean extrude) {
        if (!currNibble.isNullNibbleUpdating()) {
            return;
        }
        final boolean[] emptinessMap = this.getEmptinessMap(chunkX, chunkZ);
        int lowestY = super.minLightSection - 1;
        int currY = super.maxSection;
        while (currY >= super.minSection) {
            Label_0091: {
                if (emptinessMap == null) {
                    final LevelChunkSection current = this.getChunkSection(chunkX, currY, chunkZ);
                    if (current != null) {
                        if (!current.hasOnlyAir()) {
                            break Label_0091;
                        }
                    }
                }
                else if (!emptinessMap[currY - super.minSection]) {
                    break Label_0091;
                }
                --currY;
                continue;
            }
            lowestY = currY;
            break;
        }
        if (chunkY > lowestY) {
            final SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
            nibble.setNonNull();
            nibble.setFull();
            return;
        }
        if (extrude) {
            for (currY = chunkY + 1; currY <= super.maxLightSection; ++currY) {
                final SWMRNibbleArray nibble2 = this.getNibbleFromCache(chunkX, currY, chunkZ);
                if (nibble2 != null && !nibble2.isNullNibbleUpdating()) {
                    currNibble.setNonNull();
                    currNibble.extrudeLower(nibble2);
                    break;
                }
            }
        }
        else {
            currNibble.setNonNull();
        }
    }
    
    protected final void rewriteNibbleCacheForSkylight(final ChunkAccess chunk) {
        for (int index = 0, max = super.nibbleCache.length; index < max; ++index) {
            final SWMRNibbleArray nibble = super.nibbleCache[index];
            if (nibble != null && nibble.isNullNibbleUpdating()) {
                super.nibbleCache[index] = null;
                nibble.updateVisible();
            }
        }
    }
    
    protected final boolean checkNullSection(final int chunkX, final int chunkY, final int chunkZ, final boolean extrudeInitialised) {
        if (chunkY < super.minLightSection || chunkY > super.maxLightSection || this.nullPropagationCheckCache[chunkY - super.minLightSection]) {
            return false;
        }
        this.nullPropagationCheckCache[chunkY - super.minLightSection] = true;
        boolean needInitNeighbours = false;
    Label_0111:
        for (int dz = -1; dz <= 1; ++dz) {
            for (int dx = -1; dx <= 1; ++dx) {
                final SWMRNibbleArray nibble = this.getNibbleFromCache(dx + chunkX, chunkY, dz + chunkZ);
                if (nibble != null && !nibble.isNullNibbleUpdating()) {
                    needInitNeighbours = true;
                    break Label_0111;
                }
            }
        }
        if (needInitNeighbours) {
            for (int dz = -1; dz <= 1; ++dz) {
                for (int dx = -1; dx <= 1; ++dx) {
                    this.initNibble(dx + chunkX, chunkY, dz + chunkZ, (dx | dz) != 0x0 || extrudeInitialised, true);
                }
            }
        }
        return needInitNeighbours;
    }
    
    protected final int getLightLevelExtruded(final int worldX, final int worldY, final int worldZ) {
        final int chunkX = worldX >> 4;
        int chunkY = worldY >> 4;
        final int chunkZ = worldZ >> 4;
        SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (nibble != null) {
            return nibble.getUpdating(worldX, worldY, worldZ);
        }
        while (++chunkY <= super.maxLightSection) {
            nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
            if (nibble != null) {
                return nibble.getUpdating(worldX, 0, worldZ);
            }
        }
        return 15;
    }
    
    @Override
    protected boolean[] getEmptinessMap(final ChunkAccess chunk) {
        return chunk.starlight$getSkyEmptinessMap();
    }
    
    @Override
    protected void setEmptinessMap(final ChunkAccess chunk, final boolean[] to) {
        chunk.starlight$setSkyEmptinessMap(to);
    }
    
    @Override
    protected SWMRNibbleArray[] getNibblesOnChunk(final ChunkAccess chunk) {
        return chunk.starlight$getSkyNibbles();
    }
    
    @Override
    protected void setNibbles(final ChunkAccess chunk, final SWMRNibbleArray[] to) {
        chunk.starlight$setSkyNibbles(to);
    }
    
    @Override
    protected boolean canUseChunk(final ChunkAccess chunk) {
        return chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && (super.isClientSide || chunk.isLightCorrect());
    }
    
    @Override
    protected void checkChunkEdges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final int fromSection, final int toSection) {
        Arrays.fill(this.nullPropagationCheckCache, false);
        this.rewriteNibbleCacheForSkylight(chunk);
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        for (int y = toSection; y >= fromSection; --y) {
            this.checkNullSection(chunkX, y, chunkZ, true);
        }
        super.checkChunkEdges(lightAccess, chunk, fromSection, toSection);
    }
    
    @Override
    protected void checkChunkEdges(final LightChunkGetter lightAccess, final ChunkAccess chunk, final ShortCollection sections) {
        Arrays.fill(this.nullPropagationCheckCache, false);
        this.rewriteNibbleCacheForSkylight(chunk);
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        final ShortIterator iterator = sections.iterator();
        while (iterator.hasNext()) {
            final int y = iterator.nextShort();
            this.checkNullSection(chunkX, y, chunkZ, true);
        }
        super.checkChunkEdges(lightAccess, chunk, sections);
    }
    
    @Override
    protected void checkBlock(final LightChunkGetter lightAccess, final int worldX, final int worldY, final int worldZ) {
        final int encodeOffset = super.coordinateOffset;
        final int currentLevel = this.getLightLevel(worldX, worldY, worldZ);
        if (currentLevel == 15) {
            this.appendToIncreaseQueue(((long)(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)currentLevel & 0xFL) << 28 | 0x3F00000000L | Long.MIN_VALUE);
        }
        else {
            this.setLightLevel(worldX, worldY, worldZ, 0);
        }
        this.appendToDecreaseQueue(((long)(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)currentLevel & 0xFL) << 28 | 0x3F00000000L);
    }
    
    @Override
    protected int calculateLightValue(final LightChunkGetter lightAccess, final int worldX, final int worldY, final int worldZ, final int expect) {
        if (expect == 15) {
            return expect;
        }
        final int sectionOffset = super.chunkSectionIndexOffset;
        final BlockState centerState = this.getBlockState(worldX, worldY, worldZ);
        final int opacity = Math.max(1, centerState.getLightBlock());
        BlockState conditionallyOpaqueState;
        if (centerState.starlight$isConditionallyFullOpaque()) {
            conditionallyOpaqueState = centerState;
        }
        else {
            conditionallyOpaqueState = null;
        }
        int level = 0;
        for (final AxisDirection direction : StarLightEngine.AXIS_DIRECTIONS) {
            final int offX = worldX + direction.x;
            final int offY = worldY + direction.y;
            final int offZ = worldZ + direction.z;
            final int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
            final int neighbourLevel = this.getLightLevel(sectionIndex, (offX & 0xF) | (offZ & 0xF) << 4 | (offY & 0xF) << 8);
            Label_0280: {
                if (neighbourLevel - 1 > level) {
                    final BlockState neighbourState = this.getBlockState(offX, offY, offZ);
                    if (neighbourState.starlight$isConditionallyFullOpaque()) {
                        final VoxelShape neighbourFace = neighbourState.getFaceOcclusionShape(direction.opposite.nms);
                        final VoxelShape thisFace = (conditionallyOpaqueState == null) ? Shapes.empty() : conditionallyOpaqueState.getFaceOcclusionShape(direction.nms);
                        if (Shapes.faceShapeOccludes(thisFace, neighbourFace)) {
                            break Label_0280;
                        }
                    }
                    final int calculated = neighbourLevel - opacity;
                    level = Math.max(calculated, level);
                    if (level > expect) {
                        return level;
                    }
                }
            }
        }
        return level;
    }
    
    @Override
    protected void propagateBlockChanges(final LightChunkGetter lightAccess, final ChunkAccess atChunk, final Set<BlockPos> positions) {
        this.rewriteNibbleCacheForSkylight(atChunk);
        Arrays.fill(this.nullPropagationCheckCache, false);
        final BlockGetter world = lightAccess.getLevel();
        final int chunkX = atChunk.getPos().x;
        final int chunkZ = atChunk.getPos().z;
        final int heightMapOffset = chunkX * -16 + chunkZ * -256;
        for (final BlockPos pos : positions) {
            final int index = pos.getX() + (pos.getZ() << 4) + heightMapOffset;
            final int curr = this.heightMapBlockChange[index];
            if (pos.getY() > curr) {
                this.heightMapBlockChange[index] = pos.getY();
            }
        }
        for (int index2 = 0; index2 < 256; ++index2) {
            final int maxY = this.heightMapBlockChange[index2];
            if (maxY != Integer.MIN_VALUE) {
                this.heightMapBlockChange[index2] = Integer.MIN_VALUE;
                final int columnX = (index2 & 0xF) | chunkX << 4;
                final int columnZ = index2 >>> 4 | chunkZ << 4;
                final int maxPropagationY = this.tryPropagateSkylight(world, columnX, maxY, columnZ, true, true);
                final long propagateDirection = AxisDirection.POSITIVE_Y.everythingButThisDirection;
                final int encodeOffset = super.coordinateOffset;
                if (this.getLightLevelExtruded(columnX, maxPropagationY, columnZ) == 15) {
                    this.checkNullSection(columnX >> 4, maxPropagationY >> 4, columnZ >> 4, true);
                    for (int currY = maxPropagationY; currY >= super.minLightSection << 4; --currY) {
                        if ((currY & 0xF) == 0xF) {
                            this.checkNullSection(columnX >> 4, currY >> 4, columnZ >> 4, true);
                        }
                        final SWMRNibbleArray nibble = this.getNibbleFromCache(columnX >> 4, currY >> 4, columnZ >> 4);
                        if (nibble == null) {
                            currY &= 0xFFFFFFF0;
                        }
                        else {
                            if (nibble.getUpdating(columnX, currY, columnZ) != 15) {
                                break;
                            }
                            this.appendToDecreaseQueue(((long)(columnX + (columnZ << 6) + (currY << 12) + encodeOffset) & 0xFFFFFFFL) | 0xF0000000L | propagateDirection << 32);
                        }
                    }
                }
            }
        }
        this.processDelayedIncreases();
        this.processDelayedDecreases();
        for (final BlockPos pos : positions) {
            this.checkBlock(lightAccess, pos.getX(), pos.getY(), pos.getZ());
        }
        this.performLightDecrease(lightAccess);
    }
    
    @Override
    protected void lightChunk(final LightChunkGetter lightAccess, final ChunkAccess chunk, final boolean needsEdgeChecks) {
        this.rewriteNibbleCacheForSkylight(chunk);
        Arrays.fill(this.nullPropagationCheckCache, false);
        final BlockGetter world = lightAccess.getLevel();
        final ChunkPos chunkPos = chunk.getPos();
        final int chunkX = chunkPos.x;
        final int chunkZ = chunkPos.z;
        final LevelChunkSection[] sections = chunk.getSections();
        int highestNonEmptySection = super.maxSection;
        while (highestNonEmptySection == super.minSection - 1 || sections[highestNonEmptySection - super.minSection] == null || sections[highestNonEmptySection - super.minSection].hasOnlyAir()) {
            this.checkNullSection(chunkX, highestNonEmptySection, chunkZ, false);
            for (final AxisDirection direction : StarLightEngine.ONLY_HORIZONTAL_DIRECTIONS) {
                final int neighbourX = chunkX + direction.x;
                final int neighbourZ = chunkZ + direction.z;
                final SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(neighbourX, highestNonEmptySection, neighbourZ);
                if (neighbourNibble != null) {
                    int incX;
                    int incZ;
                    int startX;
                    int startZ;
                    if (direction.x != 0) {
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
                        if (direction.z < 0) {
                            startZ = chunkZ << 4;
                        }
                        else {
                            startZ = (chunkZ << 4 | 0xF);
                        }
                        startX = chunkX << 4;
                    }
                    final int encodeOffset = super.coordinateOffset;
                    final long propagateDirection = 1L << direction.ordinal();
                    for (int currY = highestNonEmptySection << 4, maxY = currY | 0xF; currY <= maxY; ++currY) {
                        for (int i = 0, currX = startX, currZ = startZ; i < 16; ++i, currX += incX, currZ += incZ) {
                            this.appendToIncreaseQueue(((long)(currX + (currZ << 6) + (currY << 12) + encodeOffset) & 0xFFFFFFFL) | 0xF0000000L | propagateDirection << 32);
                        }
                    }
                }
            }
            if (highestNonEmptySection-- == super.minSection - 1) {
                break;
            }
        }
        if (highestNonEmptySection >= super.minSection) {
            final int minX = chunkPos.x << 4;
            final int maxX = chunkPos.x << 4 | 0xF;
            final int minZ = chunkPos.z << 4;
            final int maxZ = chunkPos.z << 4 | 0xF;
            final int startY = highestNonEmptySection << 4 | 0xF;
            for (int currZ2 = minZ; currZ2 <= maxZ; ++currZ2) {
                for (int currX2 = minX; currX2 <= maxX; ++currX2) {
                    this.tryPropagateSkylight(world, currX2, startY + 1, currZ2, false, false);
                }
            }
        }
        if (needsEdgeChecks) {
            this.performLightIncrease(lightAccess);
            for (int y = highestNonEmptySection; y >= super.minLightSection; --y) {
                this.checkNullSection(chunkX, y, chunkZ, false);
            }
            super.checkChunkEdges(lightAccess, chunk, super.minLightSection, highestNonEmptySection);
        }
        else {
            for (int y = highestNonEmptySection; y >= super.minLightSection; --y) {
                this.checkNullSection(chunkX, y, chunkZ, false);
            }
            this.propagateNeighbourLevels(lightAccess, chunk, super.minLightSection, highestNonEmptySection);
            this.performLightIncrease(lightAccess);
        }
    }
    
    protected final void processDelayedIncreases() {
        final long[] queue = super.increaseQueue;
        final int decodeOffsetX = -super.encodeOffsetX;
        final int decodeOffsetY = -super.encodeOffsetY;
        final int decodeOffsetZ = -super.encodeOffsetZ;
        for (int i = 0, len = super.increaseQueueInitialLength; i < len; ++i) {
            final long queueValue = queue[i];
            final int posX = ((int)queueValue & 0x3F) + decodeOffsetX;
            final int posZ = ((int)queueValue >>> 6 & 0x3F) + decodeOffsetZ;
            final int posY = ((int)queueValue >>> 12 & 0xFFFF) + decodeOffsetY;
            final int propagatedLightLevel = (int)(queueValue >>> 28 & 0xFL);
            this.setLightLevel(posX, posY, posZ, propagatedLightLevel);
        }
    }
    
    protected final void processDelayedDecreases() {
        final long[] queue = super.decreaseQueue;
        final int decodeOffsetX = -super.encodeOffsetX;
        final int decodeOffsetY = -super.encodeOffsetY;
        final int decodeOffsetZ = -super.encodeOffsetZ;
        for (int i = 0, len = super.decreaseQueueInitialLength; i < len; ++i) {
            final long queueValue = queue[i];
            final int posX = ((int)queueValue & 0x3F) + decodeOffsetX;
            final int posZ = ((int)queueValue >>> 6 & 0x3F) + decodeOffsetZ;
            final int posY = ((int)queueValue >>> 12 & 0xFFFF) + decodeOffsetY;
            this.setLightLevel(posX, posY, posZ, 0);
        }
    }
    
    protected final int tryPropagateSkylight(final BlockGetter world, final int worldX, int startY, final int worldZ, final boolean extrudeInitialised, final boolean delayLightSet) {
        final int encodeOffset = super.coordinateOffset;
        final long propagateDirection = AxisDirection.POSITIVE_Y.everythingButThisDirection;
        if (this.getLightLevelExtruded(worldX, startY + 1, worldZ) != 15) {
            return startY;
        }
        this.checkNullSection(worldX >> 4, startY >> 4, worldZ >> 4, extrudeInitialised);
        BlockState above = this.getBlockState(worldX, startY + 1, worldZ);
        while (startY >= super.minLightSection << 4) {
            if ((startY & 0xF) == 0xF) {
                this.checkNullSection(worldX >> 4, startY >> 4, worldZ >> 4, extrudeInitialised);
            }
            final BlockState current = this.getBlockState(worldX, startY, worldZ);
            VoxelShape fromShape;
            if (above.starlight$isConditionallyFullOpaque()) {
                fromShape = above.getFaceOcclusionShape(AxisDirection.NEGATIVE_Y.nms);
                if (Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
                    break;
                }
            }
            else {
                fromShape = Shapes.empty();
            }
            long flags = 0L;
            if (current.starlight$isConditionallyFullOpaque()) {
                final VoxelShape cullingFace = current.getFaceOcclusionShape(AxisDirection.POSITIVE_Y.nms);
                if (Shapes.faceShapeOccludes(fromShape, cullingFace)) {
                    break;
                }
                flags |= Long.MIN_VALUE;
            }
            final int opacity = current.getLightBlock();
            if (opacity > 0) {
                break;
            }
            this.appendToIncreaseQueue(((long)(worldX + (worldZ << 6) + (startY << 12) + encodeOffset) & 0xFFFFFFFL) | 0xF0000000L | propagateDirection << 32 | flags);
            above = current;
            if (this.getNibbleFromCache(worldX >> 4, startY >> 4, worldZ >> 4) == null) {
                --super.increaseQueueInitialLength;
                startY &= 0xFFFFFFF0;
                above = StarLightEngine.AIR_BLOCK_STATE;
            }
            else if (!delayLightSet) {
                this.setLightLevel(worldX, startY, worldZ, 15);
            }
            --startY;
        }
        return startY;
    }
}
