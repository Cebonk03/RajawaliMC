// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;

@FunctionalInterface
public interface PostPlacementProcessor
{
    public static final PostPlacementProcessor NONE = (level, structureManager, generator, random, box, chunkPos, pieces) -> {};
    
    void afterPlace(final WorldGenLevel p0, final StructureManager p1, final ChunkGenerator p2, final RandomSource p3, final BoundingBox p4, final ChunkPos p5, final PiecesContainer p6);
}
