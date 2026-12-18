// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class IglooStructure extends Structure
{
    public static final MapCodec<IglooStructure> CODEC;
    
    public IglooStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return Structure.onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, structurePiecesBuilder -> this.generatePieces(structurePiecesBuilder, context));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final ChunkPos chunkPos = context.chunkPos();
        final WorldgenRandom worldgenRandom = context.random();
        final BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), 90, chunkPos.getMinBlockZ());
        final Rotation random = Rotation.getRandom(worldgenRandom);
        IglooPieces.addPieces(context.structureTemplateManager(), blockPos, random, builder, worldgenRandom);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.IGLOO;
    }
    
    static {
        CODEC = Structure.simpleCodec(IglooStructure::new);
    }
}
