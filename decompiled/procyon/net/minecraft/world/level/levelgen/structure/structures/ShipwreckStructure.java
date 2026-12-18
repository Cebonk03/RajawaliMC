// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class ShipwreckStructure extends Structure
{
    public static final MapCodec<ShipwreckStructure> CODEC;
    public final boolean isBeached;
    
    public ShipwreckStructure(final StructureSettings settings, final boolean isBeached) {
        super(settings);
        this.isBeached = isBeached;
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final Heightmap.Types types = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
        return Structure.onTopOfChunkCenter(context, types, structurePiecesBuilder -> this.generatePieces(structurePiecesBuilder, context));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final Rotation random = Rotation.getRandom(context.random());
        final BlockPos blockPos = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
        final ShipwreckPieces.ShipwreckPiece shipwreckPiece = ShipwreckPieces.addRandomPiece(context.structureTemplateManager(), blockPos, random, builder, context.random(), this.isBeached);
        if (shipwreckPiece.isTooBigToFitInWorldGenRegion()) {
            final BoundingBox boundingBox = shipwreckPiece.getBoundingBox();
            int i;
            if (this.isBeached) {
                final int lowestY = Structure.getLowestY(context, boundingBox.minX(), boundingBox.getXSpan(), boundingBox.minZ(), boundingBox.getZSpan());
                i = shipwreckPiece.calculateBeachedPosition(lowestY, context.random());
            }
            else {
                i = Structure.getMeanFirstOccupiedHeight(context, boundingBox.minX(), boundingBox.getXSpan(), boundingBox.minZ(), boundingBox.getZSpan());
            }
            shipwreckPiece.adjustPositionHeight(i);
        }
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.SHIPWRECK;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), Codec.BOOL.fieldOf("is_beached").forGetter(shipwreckStructure -> shipwreckStructure.isBeached)).apply(instance, ShipwreckStructure::new));
    }
}
