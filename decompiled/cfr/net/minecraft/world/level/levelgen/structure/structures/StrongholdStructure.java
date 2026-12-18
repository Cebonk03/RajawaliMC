/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import com.universeprojects.config.UniverseConfig;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;

public class StrongholdStructure
extends Structure {
    public static final MapCodec<StrongholdStructure> CODEC = StrongholdStructure.simpleCodec(StrongholdStructure::new);
    private static transient /* synthetic */ String sMfkAYaRaY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StrongholdStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        return Optional.of(new Structure.GenerationStub(context.chunkPos().getWorldPosition(), structurePiecesBuilder -> StrongholdStructure.generatePieces(structurePiecesBuilder, context)));
    }

    private static void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        StrongholdPieces.StartPiece startPiece;
        int i = 0;
        do {
            builder.clear();
            context.random().setLargeFeatureSeed(context.seed() + (long)i++, context.chunkPos().x, context.chunkPos().z);
            StrongholdPieces.resetPieces();
            startPiece = new StrongholdPieces.StartPiece(context.random(), context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2));
            builder.addPiece(startPiece);
            startPiece.addChildren(startPiece, builder, context.random());
            List<StructurePiece> list = startPiece.pendingChildren;
            while (!list.isEmpty()) {
                int randomInt = context.random().nextInt(list.size());
                StructurePiece structurePiece = list.remove(randomInt);
                structurePiece.addChildren(startPiece, builder, context.random());
            }
            int maxY = UniverseConfig.strongholdMaxYLevel == 321 ? context.chunkGenerator().getSeaLevel() : UniverseConfig.strongholdMaxYLevel;
            int minY = UniverseConfig.strongholdMinYLevel == -65 ? context.chunkGenerator().getMinY() : UniverseConfig.strongholdMinYLevel;
            builder.moveBelowSeaLevel(maxY, minY, context.random(), 10);
        } while (builder.isEmpty() || startPiece.portalRoomPiece == null);
    }

    @Override
    public StructureType<?> type() {
        return StructureType.STRONGHOLD;
    }
}

