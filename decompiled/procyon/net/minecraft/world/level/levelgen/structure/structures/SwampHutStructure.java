// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class SwampHutStructure extends Structure
{
    public static final MapCodec<SwampHutStructure> CODEC;
    
    public SwampHutStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return Structure.onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, structurePiecesBuilder -> generatePieces(structurePiecesBuilder, context));
    }
    
    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        builder.addPiece(new SwampHutPiece(context.random(), context.chunkPos().getMinBlockX(), context.chunkPos().getMinBlockZ()));
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.SWAMP_HUT;
    }
    
    static {
        CODEC = Structure.simpleCodec(SwampHutStructure::new);
    }
}
