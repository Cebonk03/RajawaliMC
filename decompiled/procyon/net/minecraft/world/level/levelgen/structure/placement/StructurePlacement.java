// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.placement;

import net.minecraft.util.StringRepresentable;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import javax.annotation.Nullable;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.Codec;

public abstract class StructurePlacement
{
    public static final Codec<StructurePlacement> CODEC;
    private static final int HIGHLY_ARBITRARY_RANDOM_SALT = 10387320;
    public final Vec3i locateOffset;
    public final FrequencyReductionMethod frequencyReductionMethod;
    public final float frequency;
    public final int salt;
    public final Optional<ExclusionZone> exclusionZone;
    
    protected static <S extends StructurePlacement> Products.P5<RecordCodecBuilder.Mu<S>, Vec3i, FrequencyReductionMethod, Float, Integer, Optional<ExclusionZone>> placementCodec(final RecordCodecBuilder.Instance<S> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<S>, Vec3i>)Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(StructurePlacement::locateOffset), (App<RecordCodecBuilder.Mu<S>, FrequencyReductionMethod>)FrequencyReductionMethod.CODEC.optionalFieldOf("frequency_reduction_method", FrequencyReductionMethod.DEFAULT).forGetter(StructurePlacement::frequencyReductionMethod), (App<RecordCodecBuilder.Mu<S>, Float>)Codec.floatRange(0.0f, 1.0f).optionalFieldOf("frequency", 1.0f).forGetter(StructurePlacement::frequency), (App<RecordCodecBuilder.Mu<S>, Integer>)ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(StructurePlacement::salt), (App<RecordCodecBuilder.Mu<S>, Optional<ExclusionZone>>)ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(StructurePlacement::exclusionZone));
    }
    
    protected StructurePlacement(final Vec3i locateOffset, final FrequencyReductionMethod frequencyReductionMethod, final float frequency, final int salt, final Optional<ExclusionZone> exclusionZone) {
        this.locateOffset = locateOffset;
        this.frequencyReductionMethod = frequencyReductionMethod;
        this.frequency = frequency;
        this.salt = salt;
        this.exclusionZone = exclusionZone;
    }
    
    protected Vec3i locateOffset() {
        return this.locateOffset;
    }
    
    protected FrequencyReductionMethod frequencyReductionMethod() {
        return this.frequencyReductionMethod;
    }
    
    protected float frequency() {
        return this.frequency;
    }
    
    protected int salt() {
        return this.salt;
    }
    
    protected Optional<ExclusionZone> exclusionZone() {
        return this.exclusionZone;
    }
    
    @Deprecated
    @DoNotUse
    public boolean isStructureChunk(final ChunkGeneratorStructureState structureState, final int x, final int z) {
        return this.isStructureChunk(structureState, x, z, null);
    }
    
    public boolean isStructureChunk(final ChunkGeneratorStructureState structureState, final int x, final int z, @Nullable final ResourceKey<StructureSet> structureSetKey) {
        Integer saltOverride = null;
        if (structureSetKey != null) {
            if (structureSetKey == BuiltinStructureSets.MINESHAFTS) {
                saltOverride = structureState.conf.mineshaftSeed;
            }
            else if (structureSetKey == BuiltinStructureSets.BURIED_TREASURES) {
                saltOverride = structureState.conf.buriedTreasureSeed;
            }
        }
        return this.isPlacementChunk(structureState, x, z) && this.applyAdditionalChunkRestrictions(x, z, structureState.getLevelSeed(), saltOverride) && this.applyInteractionsWithOtherStructures(structureState, x, z);
    }
    
    public boolean applyAdditionalChunkRestrictions(final int regionX, final int regionZ, final long levelSeed, @Nullable final Integer saltOverride) {
        return this.frequency >= 1.0f || this.frequencyReductionMethod.shouldGenerate(levelSeed, this.salt, regionX, regionZ, this.frequency, saltOverride);
    }
    
    public boolean applyInteractionsWithOtherStructures(final ChunkGeneratorStructureState structureState, final int x, final int z) {
        return !this.exclusionZone.isPresent() || !this.exclusionZone.get().isPlacementForbidden(structureState, x, z);
    }
    
    protected abstract boolean isPlacementChunk(final ChunkGeneratorStructureState p0, final int p1, final int p2);
    
    public BlockPos getLocatePos(final ChunkPos chunkPos) {
        return new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ()).offset(this.locateOffset());
    }
    
    public abstract StructurePlacementType<?> type();
    
    private static boolean probabilityReducer(final long levelSeed, final int regionX, final int regionZ, final int salt, final float frequency, @Nullable final Integer saltOverride) {
        WorldgenRandom worldgenRandom;
        if (UniverseConfig.useSecureSeedLogic) {
            worldgenRandom = new WorldgenCryptoRandom(regionX, regionZ, Globals.Salt.UNDEFINED, salt);
        }
        else {
            worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
            worldgenRandom.setLargeFeatureWithSalt(levelSeed, regionX, regionZ, salt);
        }
        return worldgenRandom.nextFloat() < frequency;
    }
    
    private static boolean legacyProbabilityReducerWithDouble(final long baseSeed, final int salt, final int chunkX, final int chunkZ, final float frequency, @Nullable final Integer saltOverride) {
        final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        if (saltOverride == null) {
            worldgenRandom.setLargeFeatureSeed(baseSeed, chunkX, chunkZ);
        }
        else {
            worldgenRandom.setLargeFeatureWithSalt(baseSeed, chunkX, chunkZ, saltOverride);
        }
        return worldgenRandom.nextDouble() < frequency;
    }
    
    private static boolean legacyArbitrarySaltProbabilityReducer(final long levelSeed, final int salt, final int regionX, final int regionZ, final float frequency, @Nullable final Integer saltOverride) {
        final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureWithSalt(levelSeed, regionX, regionZ, (saltOverride != null) ? ((int)saltOverride) : 10387320);
        return worldgenRandom.nextFloat() < frequency;
    }
    
    private static boolean legacyPillagerOutpostReducer(final long levelSeed, final int salt, final int regionX, final int regionZ, final float frequency, @Nullable final Integer saltOverride) {
        final int i = regionX >> 4;
        final int i2 = regionZ >> 4;
        final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setSeed((long)(i ^ i2 << 4) ^ levelSeed);
        worldgenRandom.nextInt();
        return worldgenRandom.nextInt((int)(1.0f / frequency)) == 0;
    }
    
    static {
        CODEC = BuiltInRegistries.STRUCTURE_PLACEMENT.byNameCodec().dispatch((Function<? super StructurePlacement, ? extends StructurePlacementType<?>>)StructurePlacement::type, (Function<? super StructurePlacementType<?>, ? extends MapCodec<? extends StructurePlacement>>)StructurePlacementType::codec);
    }
    
    @Deprecated
    record ExclusionZone(Holder<StructureSet> otherSet, int chunkCount) {
        public static final Codec<ExclusionZone> CODEC;
        
        boolean isPlacementForbidden(final ChunkGeneratorStructureState structureState, final int x, final int z) {
            return structureState.hasStructureChunkInRange(this.otherSet, x, z, this.chunkCount);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryFileCodec.create(Registries.STRUCTURE_SET, StructureSet.DIRECT_CODEC, false).fieldOf("other_set").forGetter(ExclusionZone::otherSet), Codec.intRange(1, 16).fieldOf("chunk_count").forGetter(ExclusionZone::chunkCount)).apply(instance, ExclusionZone::new));
        }
    }
    
    public enum FrequencyReductionMethod implements StringRepresentable
    {
        DEFAULT("default", StructurePlacement::probabilityReducer), 
        LEGACY_TYPE_1("legacy_type_1", StructurePlacement::legacyPillagerOutpostReducer), 
        LEGACY_TYPE_2("legacy_type_2", StructurePlacement::legacyArbitrarySaltProbabilityReducer), 
        LEGACY_TYPE_3("legacy_type_3", StructurePlacement::legacyProbabilityReducerWithDouble);
        
        public static final Codec<FrequencyReductionMethod> CODEC;
        private final String name;
        private final FrequencyReducer reducer;
        
        private FrequencyReductionMethod(final String name, final FrequencyReducer reducer) {
            this.name = name;
            this.reducer = reducer;
        }
        
        public boolean shouldGenerate(final long levelSeed, final int salt, final int regionX, final int regionZ, final float frequency, @Nullable final Integer saltOverride) {
            return this.reducer.shouldGenerate(levelSeed, salt, regionX, regionZ, frequency, saltOverride);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(FrequencyReductionMethod::values);
        }
    }
    
    @FunctionalInterface
    public interface FrequencyReducer
    {
        boolean shouldGenerate(final long p0, final int p1, final int p2, final int p3, final float p4, @Nullable final Integer p5);
    }
}
