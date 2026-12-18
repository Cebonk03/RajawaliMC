// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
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

public class EndCityStructure extends Structure
{
    public static final MapCodec<EndCityStructure> CODEC;
    
    public EndCityStructure(final StructureSettings settings) {
        super(settings);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final Rotation random = Rotation.getRandom(context.random());
        final BlockPos lowestYIn5by5BoxOffset7Blocks = this.getLowestYIn5by5BoxOffset7Blocks(context, random);
        return (lowestYIn5by5BoxOffset7Blocks.getY() < 60) ? Optional.empty() : Optional.of(new GenerationStub(lowestYIn5by5BoxOffset7Blocks, structurePiecesBuilder -> this.generatePieces(structurePiecesBuilder, lowestYIn5by5BoxOffset7Blocks, random, context)));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final BlockPos startPos, final Rotation rotation, final GenerationContext context) {
        final List<StructurePiece> list = (List<StructurePiece>)Lists.newArrayList();
        EndCityPieces.startHouseTower(context.structureTemplateManager(), startPos, rotation, list, context.random());
        final List<StructurePiece> list2 = list;
        Objects.requireNonNull(builder);
        list2.forEach(builder::addPiece);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.END_CITY;
    }
    
    static {
        CODEC = Structure.simpleCodec(EndCityStructure::new);
    }
}
