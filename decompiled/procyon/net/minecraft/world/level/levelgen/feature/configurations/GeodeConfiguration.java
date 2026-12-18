// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function13;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.valueproviders.UniformInt;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import com.mojang.serialization.Codec;

public class GeodeConfiguration implements FeatureConfiguration
{
    public static final Codec<Double> CHANCE_RANGE;
    public static final Codec<GeodeConfiguration> CODEC;
    public final GeodeBlockSettings geodeBlockSettings;
    public final GeodeLayerSettings geodeLayerSettings;
    public final GeodeCrackSettings geodeCrackSettings;
    public final double usePotentialPlacementsChance;
    public final double useAlternateLayer0Chance;
    public final boolean placementsRequireLayer0Alternate;
    public final IntProvider outerWallDistance;
    public final IntProvider distributionPoints;
    public final IntProvider pointOffset;
    public final int minGenOffset;
    public final int maxGenOffset;
    public final double noiseMultiplier;
    public final int invalidBlocksThreshold;
    
    public GeodeConfiguration(final GeodeBlockSettings geodeBlockSettings, final GeodeLayerSettings geodeLayerSettings, final GeodeCrackSettings geodeCrackSettings, final double usePotentialPlacementsChance, final double useAlternateLayer0Chance, final boolean placementsRequireLayer0Alternate, final IntProvider outerWallDistance, final IntProvider distributionPoints, final IntProvider pointOffset, final int minGenOffset, final int maxGenOffset, final double noiseMultiplier, final int invalidBlocksThreshold) {
        this.geodeBlockSettings = geodeBlockSettings;
        this.geodeLayerSettings = geodeLayerSettings;
        this.geodeCrackSettings = geodeCrackSettings;
        this.usePotentialPlacementsChance = usePotentialPlacementsChance;
        this.useAlternateLayer0Chance = useAlternateLayer0Chance;
        this.placementsRequireLayer0Alternate = placementsRequireLayer0Alternate;
        this.outerWallDistance = outerWallDistance;
        this.distributionPoints = distributionPoints;
        this.pointOffset = pointOffset;
        this.minGenOffset = minGenOffset;
        this.maxGenOffset = maxGenOffset;
        this.noiseMultiplier = noiseMultiplier;
        this.invalidBlocksThreshold = invalidBlocksThreshold;
    }
    
    static {
        CHANCE_RANGE = Codec.doubleRange(0.0, 1.0);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(GeodeBlockSettings.CODEC.fieldOf("blocks").forGetter(config -> config.geodeBlockSettings), GeodeLayerSettings.CODEC.fieldOf("layers").forGetter(config -> config.geodeLayerSettings), GeodeCrackSettings.CODEC.fieldOf("crack").forGetter(config -> config.geodeCrackSettings), GeodeConfiguration.CHANCE_RANGE.fieldOf("use_potential_placements_chance").orElse(0.35).forGetter(config -> config.usePotentialPlacementsChance), GeodeConfiguration.CHANCE_RANGE.fieldOf("use_alternate_layer0_chance").orElse(0.0).forGetter(config -> config.useAlternateLayer0Chance), Codec.BOOL.fieldOf("placements_require_layer0_alternate").orElse(true).forGetter(config -> config.placementsRequireLayer0Alternate), IntProvider.codec(1, 20).fieldOf("outer_wall_distance").orElse(UniformInt.of(4, 5)).forGetter(config -> config.outerWallDistance), IntProvider.codec(1, 20).fieldOf("distribution_points").orElse(UniformInt.of(3, 4)).forGetter(config -> config.distributionPoints), IntProvider.codec(0, 10).fieldOf("point_offset").orElse(UniformInt.of(1, 2)).forGetter(config -> config.pointOffset), Codec.INT.fieldOf("min_gen_offset").orElse(-16).forGetter(config -> config.minGenOffset), Codec.INT.fieldOf("max_gen_offset").orElse(16).forGetter(config -> config.maxGenOffset), GeodeConfiguration.CHANCE_RANGE.fieldOf("noise_multiplier").orElse(0.05).forGetter(config -> config.noiseMultiplier), Codec.INT.fieldOf("invalid_blocks_threshold").forGetter(config -> config.invalidBlocksThreshold)).apply(instance, GeodeConfiguration::new));
    }
}
