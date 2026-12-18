// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class UnderwaterMagmaConfiguration implements FeatureConfiguration
{
    public static final Codec<UnderwaterMagmaConfiguration> CODEC;
    public final int floorSearchRange;
    public final int placementRadiusAroundFloor;
    public final float placementProbabilityPerValidPosition;
    
    public UnderwaterMagmaConfiguration(final int floorSearchRange, final int placementRadiusAroundFloor, final float placementProbabilityPerValidPosition) {
        this.floorSearchRange = floorSearchRange;
        this.placementRadiusAroundFloor = placementRadiusAroundFloor;
        this.placementProbabilityPerValidPosition = placementProbabilityPerValidPosition;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(0, 512).fieldOf("floor_search_range").forGetter(config -> config.floorSearchRange), Codec.intRange(0, 64).fieldOf("placement_radius_around_floor").forGetter(config -> config.placementRadiusAroundFloor), Codec.floatRange(0.0f, 1.0f).fieldOf("placement_probability_per_valid_position").forGetter(config -> config.placementProbabilityPerValidPosition)).apply(instance, UnderwaterMagmaConfiguration::new));
    }
}
