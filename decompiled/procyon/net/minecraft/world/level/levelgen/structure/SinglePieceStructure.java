// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;

public abstract class SinglePieceStructure extends Structure
{
    private final PieceConstructor constructor;
    private final int width;
    private final int depth;
    
    protected SinglePieceStructure(final PieceConstructor constructor, final int width, final int depth, final StructureSettings settings) {
        super(settings);
        this.constructor = constructor;
        this.width = width;
        this.depth = depth;
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return (Structure.getLowestY(context, this.width, this.depth) < context.chunkGenerator().getSeaLevel()) ? Optional.empty() : Structure.onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, structurePiecesBuilder -> this.generatePieces(structurePiecesBuilder, context));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final ChunkPos chunkPos = context.chunkPos();
        builder.addPiece(this.constructor.construct(context.random(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ()));
    }
    
    @FunctionalInterface
    protected interface PieceConstructor
    {
        StructurePiece construct(final WorldgenRandom p0, final int p1, final int p2);
    }
}
