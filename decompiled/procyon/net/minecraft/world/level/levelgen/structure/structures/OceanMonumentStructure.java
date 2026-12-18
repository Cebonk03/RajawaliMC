// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.Objects;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.ChunkPos;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class OceanMonumentStructure extends Structure
{
    public static final MapCodec<OceanMonumentStructure> CODEC;
    
    public OceanMonumentStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final int blockX = context.chunkPos().getBlockX(9);
        final int blockZ = context.chunkPos().getBlockZ(9);
        for (final Holder<Biome> holder : context.biomeSource().getBiomesWithin(blockX, context.chunkGenerator().getSeaLevel(), blockZ, 29, context.randomState().sampler())) {
            if (!holder.is(BiomeTags.REQUIRED_OCEAN_MONUMENT_SURROUNDING)) {
                return Optional.empty();
            }
        }
        return Structure.onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, structurePiecesBuilder -> generatePieces(structurePiecesBuilder, context));
    }
    
    private static StructurePiece createTopPiece(final ChunkPos chunkPos, final WorldgenRandom random) {
        final int i = chunkPos.getMinBlockX() - 29;
        final int i2 = chunkPos.getMinBlockZ() - 29;
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        return new OceanMonumentPieces.MonumentBuilding(random, i, i2, randomDirection);
    }
    
    private static void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        builder.addPiece(createTopPiece(context.chunkPos(), context.random()));
    }
    
    public static PiecesContainer regeneratePiecesAfterLoad(final ChunkPos chunkPos, final long seed, final PiecesContainer piecesContainer) {
        if (piecesContainer.isEmpty()) {
            return piecesContainer;
        }
        final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        worldgenRandom.setLargeFeatureSeed(seed, chunkPos.x, chunkPos.z);
        final StructurePiece structurePiece = piecesContainer.pieces().get(0);
        final BoundingBox boundingBox = structurePiece.getBoundingBox();
        final int minX = boundingBox.minX();
        final int minZ = boundingBox.minZ();
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(worldgenRandom);
        final Direction direction = Objects.requireNonNullElse(structurePiece.getOrientation(), randomDirection);
        final StructurePiece structurePiece2 = new OceanMonumentPieces.MonumentBuilding(worldgenRandom, minX, minZ, direction);
        final StructurePiecesBuilder structurePiecesBuilder = new StructurePiecesBuilder();
        structurePiecesBuilder.addPiece(structurePiece2);
        return structurePiecesBuilder.build();
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.OCEAN_MONUMENT;
    }
    
    static {
        CODEC = Structure.simpleCodec(OceanMonumentStructure::new);
    }
}
