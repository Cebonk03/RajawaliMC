// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.kinds.Applicative;
import java.util.List;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import com.mojang.datafixers.kinds.App;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.MapCodec;

public class ConcentricRingsStructurePlacement extends StructurePlacement
{
    public static final MapCodec<ConcentricRingsStructurePlacement> CODEC;
    private final int distance;
    private final int spread;
    private final int count;
    private final HolderSet<Biome> preferredBiomes;
    
    private static Products.P9<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Vec3i, FrequencyReductionMethod, Float, Integer, Optional<ExclusionZone>, Integer, Integer, Integer, HolderSet<Biome>> codec(final RecordCodecBuilder.Instance<ConcentricRingsStructurePlacement> instance) {
        final Products.P5<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Vec3i, FrequencyReductionMethod, Float, Integer, Optional<ExclusionZone>> p5 = StructurePlacement.placementCodec(instance);
        final Products.P4<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Integer, Integer, Integer, HolderSet<Biome>> p6 = instance.group((App<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Integer>)Codec.intRange(0, 1023).fieldOf("distance").forGetter(ConcentricRingsStructurePlacement::distance), (App<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Integer>)Codec.intRange(0, 1023).fieldOf("spread").forGetter(ConcentricRingsStructurePlacement::spread), (App<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Integer>)Codec.intRange(1, 4095).fieldOf("count").forGetter(ConcentricRingsStructurePlacement::count), (App<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, HolderSet<Biome>>)RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BIOME).fieldOf("preferred_biomes").forGetter(ConcentricRingsStructurePlacement::preferredBiomes));
        return new Products.P9<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Vec3i, FrequencyReductionMethod, Float, Integer, Optional<ExclusionZone>, Integer, Integer, Integer, HolderSet<Biome>>(p5.t1(), p5.t2(), p5.t3(), p5.t4(), p5.t5(), p6.t1(), p6.t2(), p6.t3(), p6.t4());
    }
    
    public ConcentricRingsStructurePlacement(final Vec3i locateOffset, final FrequencyReductionMethod frequencyReductionMethod, final float frequency, final int salt, final Optional<ExclusionZone> exclusionZone, final int distance, final int spread, final int count, final HolderSet<Biome> preferredBiomes) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        this.distance = distance;
        this.spread = spread;
        this.count = count;
        this.preferredBiomes = preferredBiomes;
    }
    
    public ConcentricRingsStructurePlacement(final int distance, final int spread, final int count, final HolderSet<Biome> preferredBiomes) {
        this(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0f, 0, Optional.empty(), distance, spread, count, preferredBiomes);
    }
    
    public int distance() {
        return this.distance;
    }
    
    public int spread() {
        return this.spread;
    }
    
    public int count() {
        return this.count;
    }
    
    public HolderSet<Biome> preferredBiomes() {
        return this.preferredBiomes;
    }
    
    @Override
    protected boolean isPlacementChunk(final ChunkGeneratorStructureState structureState, final int x, final int z) {
        final List<ChunkPos> ringPositionsFor = structureState.getRingPositionsFor(this);
        return ringPositionsFor != null && ringPositionsFor.contains(new ChunkPos(x, z));
    }
    
    @Override
    public StructurePlacementType<?> type() {
        return StructurePlacementType.CONCENTRIC_RINGS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> codec(instance).apply(instance, ConcentricRingsStructurePlacement::new));
    }
}
