// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.world.level.LevelAccessor;

public class BulkSectionAccess implements AutoCloseable
{
    private final LevelAccessor level;
    private final Long2ObjectMap<LevelChunkSection> acquiredSections;
    private LevelChunkSection lastSection;
    private long lastSectionKey;
    
    public BulkSectionAccess(final LevelAccessor level) {
        this.acquiredSections = new Long2ObjectOpenHashMap<LevelChunkSection>();
        this.level = level;
    }
    
    public LevelChunkSection getSection(final BlockPos pos) {
        final int sectionIndex = this.level.getSectionIndex(pos.getY());
        if (sectionIndex >= 0 && sectionIndex < this.level.getSectionsCount()) {
            final long packedSectionPos = SectionPos.asLong(pos);
            if (this.lastSection == null || this.lastSectionKey != packedSectionPos) {
                this.lastSection = this.acquiredSections.computeIfAbsent(packedSectionPos, section -> {
                    final ChunkAccess chunk = this.level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
                    final LevelChunkSection section1 = chunk.getSection(sectionIndex);
                    section1.acquire();
                    return section1;
                });
                this.lastSectionKey = packedSectionPos;
            }
            return this.lastSection;
        }
        return null;
    }
    
    public BlockState getBlockState(final BlockPos pos) {
        final LevelChunkSection section = this.getSection(pos);
        if (section == null) {
            return Blocks.AIR.defaultBlockState();
        }
        final int relativeBlockPosX = SectionPos.sectionRelative(pos.getX());
        final int relativeBlockPosY = SectionPos.sectionRelative(pos.getY());
        final int relativeBlockPosZ = SectionPos.sectionRelative(pos.getZ());
        return section.getBlockState(relativeBlockPosX, relativeBlockPosY, relativeBlockPosZ);
    }
    
    @Override
    public void close() {
        for (final LevelChunkSection levelChunkSection : this.acquiredSections.values()) {
            levelChunkSection.release();
        }
    }
}
