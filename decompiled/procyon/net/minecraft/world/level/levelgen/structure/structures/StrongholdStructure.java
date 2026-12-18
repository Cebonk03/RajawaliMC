// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import java.util.List;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class StrongholdStructure extends Structure
{
    public static final MapCodec<StrongholdStructure> CODEC;
    
    public StrongholdStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return Optional.of(new GenerationStub(context.chunkPos().getWorldPosition(), structurePiecesBuilder -> generatePieces(structurePiecesBuilder, context)));
    }
    
    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        int i = 0;
        StrongholdPieces.StartPiece startPiece;
        do {
            builder.clear();
            context.random().setLargeFeatureSeed(context.seed() + i++, context.chunkPos().x, context.chunkPos().z);
            StrongholdPieces.resetPieces();
            startPiece = new StrongholdPieces.StartPiece(context.random(), context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2));
            builder.addPiece(startPiece);
            startPiece.addChildren(startPiece, builder, context.random());
            final List<StructurePiece> list = startPiece.pendingChildren;
            while (!list.isEmpty()) {
                final int randomInt = context.random().nextInt(list.size());
                final StructurePiece structurePiece = list.remove(randomInt);
                structurePiece.addChildren(startPiece, builder, context.random());
            }
            final int maxY = (UniverseConfig.strongholdMaxYLevel == 321) ? context.chunkGenerator().getSeaLevel() : UniverseConfig.strongholdMaxYLevel;
            final int minY = (UniverseConfig.strongholdMinYLevel == -65) ? context.chunkGenerator().getMinY() : UniverseConfig.strongholdMinYLevel;
            builder.moveBelowSeaLevel(maxY, minY, context.random(), 10);
        } while (builder.isEmpty() || startPiece.portalRoomPiece == null);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.STRONGHOLD;
    }
    
    static {
        CODEC = Structure.simpleCodec(StrongholdStructure::new);
    }
}
