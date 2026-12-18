// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.ChunkPos;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

public class RandomSpreadStructurePlacement extends StructurePlacement
{
    public static final MapCodec<RandomSpreadStructurePlacement> CODEC;
    private final int spacing;
    private final int separation;
    private final RandomSpreadType spreadType;
    
    private static DataResult<RandomSpreadStructurePlacement> validate(final RandomSpreadStructurePlacement placement) {
        return (placement.spacing <= placement.separation) ? DataResult.error(() -> "Spacing has to be larger than separation") : DataResult.success(placement);
    }
    
    public RandomSpreadStructurePlacement(final Vec3i locateOffset, final FrequencyReductionMethod frequencyReductionMethod, final float frequency, final int salt, final Optional<ExclusionZone> exclusionZone, final int spacing, final int separation, final RandomSpreadType spreadType) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        this.spacing = spacing;
        this.separation = separation;
        this.spreadType = spreadType;
    }
    
    public RandomSpreadStructurePlacement(final int spacing, final int separation, final RandomSpreadType spreadType, final int salt) {
        this(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0f, salt, Optional.empty(), spacing, separation, spreadType);
    }
    
    public int spacing() {
        return this.spacing;
    }
    
    public int separation() {
        return this.separation;
    }
    
    public RandomSpreadType spreadType() {
        return this.spreadType;
    }
    
    public ChunkPos getPotentialStructureChunk(final long seed, final int regionX, final int regionZ) {
        final int i = Math.floorDiv(regionX, this.spacing);
        final int i2 = Math.floorDiv(regionZ, this.spacing);
        WorldgenRandom worldgenRandom;
        if (UniverseConfig.useSecureSeedLogic) {
            worldgenRandom = new WorldgenCryptoRandom(i, i2, Globals.Salt.POTENTIONAL_FEATURE, super.salt);
        }
        else {
            worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
            worldgenRandom.setLargeFeatureWithSalt(seed, i, i2, this.salt());
        }
        final int i3 = this.spacing - this.separation;
        final int i4 = this.spreadType.evaluate(worldgenRandom, i3);
        final int i5 = this.spreadType.evaluate(worldgenRandom, i3);
        return new ChunkPos(i * this.spacing + i4, i2 * this.spacing + i5);
    }
    
    @Override
    protected boolean isPlacementChunk(final ChunkGeneratorStructureState structureState, final int x, final int z) {
        final ChunkPos potentialStructureChunk = this.getPotentialStructureChunk(structureState.getLevelSeed(), x, z);
        return potentialStructureChunk.x == x && potentialStructureChunk.z == z;
    }
    
    @Override
    public StructurePlacementType<?> type() {
        return StructurePlacementType.RANDOM_SPREAD;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> StructurePlacement.placementCodec((RecordCodecBuilder.Instance<StructurePlacement>)instance).and((Products.P3<RecordCodecBuilder.Mu<StructurePlacement>, Integer, Integer, RandomSpreadType>)instance.group(Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing), Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation), RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType))).apply(instance, RandomSpreadStructurePlacement::new)).validate(RandomSpreadStructurePlacement::validate);
    }
}
