/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

public class BulkSectionAccess
implements AutoCloseable {
    private final LevelAccessor level;
    private final Long2ObjectMap<LevelChunkSection> acquiredSections = new Long2ObjectOpenHashMap<LevelChunkSection>();
    private @Nullable LevelChunkSection lastSection;
    private long lastSectionKey;
    private static transient /* synthetic */ String bBBzghcedS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BulkSectionAccess(LevelAccessor level) {
        this.level = level;
    }

    public @Nullable LevelChunkSection getSection(BlockPos pos) {
        int sectionIndex = this.level.getSectionIndex(pos.getY());
        if (sectionIndex >= 0 && sectionIndex < this.level.getSectionsCount()) {
            long packedSectionPos = SectionPos.asLong(pos);
            if (this.lastSection == null || this.lastSectionKey != packedSectionPos) {
                this.lastSection = this.acquiredSections.computeIfAbsent(packedSectionPos, section -> {
                    ChunkAccess chunk = this.level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
                    LevelChunkSection section1 = chunk.getSection(sectionIndex);
                    section1.acquire();
                    return section1;
                });
                this.lastSectionKey = packedSectionPos;
            }
            return this.lastSection;
        }
        return null;
    }

    public BlockState getBlockState(BlockPos pos) {
        LevelChunkSection section = this.getSection(pos);
        if (section == null) {
            return Blocks.AIR.defaultBlockState();
        }
        int relativeBlockPosX = SectionPos.sectionRelative(pos.getX());
        int relativeBlockPosY = SectionPos.sectionRelative(pos.getY());
        int relativeBlockPosZ = SectionPos.sectionRelative(pos.getZ());
        return section.getBlockState(relativeBlockPosX, relativeBlockPosY, relativeBlockPosZ);
    }

    @Override
    public void close() {
        for (LevelChunkSection levelChunkSection : this.acquiredSections.values()) {
            levelChunkSection.release();
        }
    }
}

