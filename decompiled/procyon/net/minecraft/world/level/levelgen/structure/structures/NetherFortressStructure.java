// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.structure.Structure;

public class NetherFortressStructure extends Structure
{
    public static final WeightedList<MobSpawnSettings.SpawnerData> FORTRESS_ENEMIES;
    public static final MapCodec<NetherFortressStructure> CODEC;
    
    public NetherFortressStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final ChunkPos chunkPos = context.chunkPos();
        final BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), 64, chunkPos.getMinBlockZ());
        return Optional.of(new GenerationStub(blockPos, structurePiecesBuilder -> generatePieces(structurePiecesBuilder, context)));
    }
    
    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final NetherFortressPieces.StartPiece startPiece = new NetherFortressPieces.StartPiece(context.random(), context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2));
        builder.addPiece(startPiece);
        startPiece.addChildren(startPiece, builder, context.random());
        final List<StructurePiece> list = startPiece.pendingChildren;
        while (!list.isEmpty()) {
            final int randomInt = context.random().nextInt(list.size());
            final StructurePiece structurePiece = list.remove(randomInt);
            structurePiece.addChildren(startPiece, builder, context.random());
        }
        builder.moveInsideHeights(context.random(), 48, 70);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.FORTRESS;
    }
    
    static {
        FORTRESS_ENEMIES = WeightedList.builder().add(new MobSpawnSettings.SpawnerData(EntityType.BLAZE, 2, 3), 10).add(new MobSpawnSettings.SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 4, 4), 5).add(new MobSpawnSettings.SpawnerData(EntityType.WITHER_SKELETON, 5, 5), 8).add(new MobSpawnSettings.SpawnerData(EntityType.SKELETON, 5, 5), 2).add(new MobSpawnSettings.SpawnerData(EntityType.MAGMA_CUBE, 4, 4), 3).build();
        CODEC = Structure.simpleCodec(NetherFortressStructure::new);
    }
}
