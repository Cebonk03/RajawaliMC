// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class OceanRuinStructure extends Structure
{
    public static final MapCodec<OceanRuinStructure> CODEC;
    public final Type biomeTemp;
    public final float largeProbability;
    public final float clusterProbability;
    
    public OceanRuinStructure(final StructureSettings settings, final Type biomeTemp, final float largeProbability, final float clusterProbability) {
        super(settings);
        this.biomeTemp = biomeTemp;
        this.largeProbability = largeProbability;
        this.clusterProbability = clusterProbability;
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        return Structure.onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, builder -> this.generatePieces(builder, context));
    }
    
    private void generatePieces(final StructurePiecesBuilder builder, final GenerationContext context) {
        final BlockPos blockPos = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
        final Rotation random = Rotation.getRandom(context.random());
        OceanRuinPieces.addPieces(context.structureTemplateManager(), blockPos, random, builder, context.random(), this);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.OCEAN_RUIN;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), Type.CODEC.fieldOf("biome_temp").forGetter(structure -> structure.biomeTemp), Codec.floatRange(0.0f, 1.0f).fieldOf("large_probability").forGetter(structure -> structure.largeProbability), Codec.floatRange(0.0f, 1.0f).fieldOf("cluster_probability").forGetter(structure -> structure.clusterProbability)).apply(instance, OceanRuinStructure::new));
    }
    
    public enum Type implements StringRepresentable
    {
        WARM("warm"), 
        COLD("cold");
        
        public static final Codec<Type> CODEC;
        @Deprecated
        public static final Codec<Type> LEGACY_CODEC;
        private final String name;
        
        private Type(final String name) {
            this.name = name;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Type::values);
            LEGACY_CODEC = ExtraCodecs.legacyEnum(Type::valueOf);
        }
    }
}
