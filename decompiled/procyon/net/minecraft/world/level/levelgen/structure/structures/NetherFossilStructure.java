// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import java.util.Optional;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class NetherFossilStructure extends Structure
{
    public static final MapCodec<NetherFossilStructure> CODEC;
    public final HeightProvider height;
    
    public NetherFossilStructure(final StructureSettings settings, final HeightProvider height) {
        super(settings);
        this.height = height;
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final WorldgenRandom worldgenRandom = context.random();
        final int i = context.chunkPos().getMinBlockX() + worldgenRandom.nextInt(16);
        final int i2 = context.chunkPos().getMinBlockZ() + worldgenRandom.nextInt(16);
        final int seaLevel = context.chunkGenerator().getSeaLevel();
        final WorldGenerationContext worldGenerationContext = new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor());
        int i3 = this.height.sample(worldgenRandom, worldGenerationContext);
        final NoiseColumn baseColumn = context.chunkGenerator().getBaseColumn(i, i2, context.heightAccessor(), context.randomState());
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(i, i3, i2);
        while (i3 > seaLevel) {
            final BlockState block = baseColumn.getBlock(i3);
            final BlockState block2 = baseColumn.getBlock(--i3);
            if (block.isAir()) {
                if (block2.is(Blocks.SOUL_SAND)) {
                    break;
                }
                if (block2.isFaceSturdy(EmptyBlockGetter.INSTANCE, mutableBlockPos.setY(i3), Direction.UP)) {
                    break;
                }
                continue;
            }
        }
        if (i3 <= seaLevel) {
            return Optional.empty();
        }
        final BlockPos blockPos = new BlockPos(i, i3, i2);
        return Optional.of(new GenerationStub(blockPos, structurePiecesBuilder -> NetherFossilPieces.addPieces(context.structureTemplateManager(), structurePiecesBuilder, worldgenRandom, blockPos)));
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.NETHER_FOSSIL;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), HeightProvider.CODEC.fieldOf("height").forGetter(structure -> structure.height)).apply(instance, NetherFossilStructure::new));
    }
}
