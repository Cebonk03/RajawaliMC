// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.Codec;

public class LargeDripstoneConfiguration implements FeatureConfiguration
{
    public static final Codec<LargeDripstoneConfiguration> CODEC;
    public final int floorToCeilingSearchRange;
    public final IntProvider columnRadius;
    public final FloatProvider heightScale;
    public final float maxColumnRadiusToCaveHeightRatio;
    public final FloatProvider stalactiteBluntness;
    public final FloatProvider stalagmiteBluntness;
    public final FloatProvider windSpeed;
    public final int minRadiusForWind;
    public final float minBluntnessForWind;
    
    public LargeDripstoneConfiguration(final int floorToCeilingSearchRange, final IntProvider columnRadius, final FloatProvider heightScale, final float maxColumnRadiusToCaveHeightRatio, final FloatProvider stalactiteBluntness, final FloatProvider stalagmiteBluntness, final FloatProvider windSpeed, final int minRadiusForWind, final float minBluntnessForWind) {
        this.floorToCeilingSearchRange = floorToCeilingSearchRange;
        this.columnRadius = columnRadius;
        this.heightScale = heightScale;
        this.maxColumnRadiusToCaveHeightRatio = maxColumnRadiusToCaveHeightRatio;
        this.stalactiteBluntness = stalactiteBluntness;
        this.stalagmiteBluntness = stalagmiteBluntness;
        this.windSpeed = windSpeed;
        this.minRadiusForWind = minRadiusForWind;
        this.minBluntnessForWind = minBluntnessForWind;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(1, 512).fieldOf("floor_to_ceiling_search_range").orElse(30).forGetter(config -> config.floorToCeilingSearchRange), IntProvider.codec(1, 60).fieldOf("column_radius").forGetter(config -> config.columnRadius), FloatProvider.codec(0.0f, 20.0f).fieldOf("height_scale").forGetter(config -> config.heightScale), Codec.floatRange(0.1f, 1.0f).fieldOf("max_column_radius_to_cave_height_ratio").forGetter(config -> config.maxColumnRadiusToCaveHeightRatio), FloatProvider.codec(0.1f, 10.0f).fieldOf("stalactite_bluntness").forGetter(config -> config.stalactiteBluntness), FloatProvider.codec(0.1f, 10.0f).fieldOf("stalagmite_bluntness").forGetter(config -> config.stalagmiteBluntness), FloatProvider.codec(0.0f, 2.0f).fieldOf("wind_speed").forGetter(config -> config.windSpeed), Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter(config -> config.minRadiusForWind), Codec.floatRange(0.0f, 5.0f).fieldOf("min_bluntness_for_wind").forGetter(config -> config.minBluntnessForWind)).apply(instance, LargeDripstoneConfiguration::new));
    }
}
