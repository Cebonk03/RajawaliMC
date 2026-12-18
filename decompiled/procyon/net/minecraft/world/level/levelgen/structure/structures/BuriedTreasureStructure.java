// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class BuriedTreasureStructure extends Structure
{
    public static final MapCodec<BuriedTreasureStructure> CODEC;
    
    public BuriedTreasureStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return Structure.onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, structurePiecesBuilder -> generatePieces(structurePiecesBuilder, context));
    }
    
    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final BlockPos blockPos = new BlockPos(context.chunkPos().getBlockX(9), 90, context.chunkPos().getBlockZ(9));
        builder.addPiece(new BuriedTreasurePieces.BuriedTreasurePiece(blockPos));
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.BURIED_TREASURE;
    }
    
    static {
        CODEC = Structure.simpleCodec(BuriedTreasureStructure::new);
    }
}
