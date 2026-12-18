// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import java.util.List;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class WoodlandMansionStructure extends Structure
{
    public static final MapCodec<WoodlandMansionStructure> CODEC;
    
    public WoodlandMansionStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final Rotation random = Rotation.getRandom(context.random());
        final BlockPos lowestYIn5by5BoxOffset7Blocks = this.getLowestYIn5by5BoxOffset7Blocks(context, random);
        return (lowestYIn5by5BoxOffset7Blocks.getY() < 60) ? Optional.empty() : Optional.of(new GenerationStub(lowestYIn5by5BoxOffset7Blocks, structurePiecesBuilder -> this.generatePieces(structurePiecesBuilder, context, lowestYIn5by5BoxOffset7Blocks, random)));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context, final BlockPos pos, final Rotation rotation) {
        final List<WoodlandMansionPieces.WoodlandMansionPiece> list = (List<WoodlandMansionPieces.WoodlandMansionPiece>)Lists.newLinkedList();
        WoodlandMansionPieces.generateMansion(context.structureTemplateManager(), pos, rotation, list, context.random());
        final List<WoodlandMansionPieces.WoodlandMansionPiece> list2 = list;
        Objects.requireNonNull(builder);
        list2.forEach(builder::addPiece);
    }
    
    @Override
    public void afterPlace(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator chunkGenerator, final RandomSource random, final BoundingBox boundingBox, final ChunkPos chunkPos, final PiecesContainer pieces) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final int minY = level.getMinY();
        final BoundingBox boundingBox2 = pieces.calculateBoundingBox();
        final int minY2 = boundingBox2.minY();
        for (int x = boundingBox.minX(); x <= boundingBox.maxX(); ++x) {
            for (int z = boundingBox.minZ(); z <= boundingBox.maxZ(); ++z) {
                mutableBlockPos.set(x, minY2, z);
                if (!level.isEmptyBlock(mutableBlockPos) && boundingBox2.isInside(mutableBlockPos) && pieces.isInsidePiece(mutableBlockPos)) {
                    for (int i = minY2 - 1; i > minY; --i) {
                        mutableBlockPos.setY(i);
                        if (!level.isEmptyBlock(mutableBlockPos) && !level.getBlockState(mutableBlockPos).liquid()) {
                            break;
                        }
                        level.setBlock(mutableBlockPos, Blocks.COBBLESTONE.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.WOODLAND_MANSION;
    }
    
    static {
        CODEC = Structure.simpleCodec(WoodlandMansionStructure::new);
    }
}
