// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.util.valueproviders.FloatProvider;
import com.mojang.serialization.Codec;

public class CanyonCarverConfiguration extends CarverConfiguration
{
    public static final Codec<CanyonCarverConfiguration> CODEC;
    public final FloatProvider verticalRotation;
    public final CanyonShapeConfiguration shape;
    
    public CanyonCarverConfiguration(final float probability, final HeightProvider y, final FloatProvider yScale, final VerticalAnchor lavaLevel, final CarverDebugSettings debugSettings, final HolderSet<Block> replaceable, final FloatProvider verticalRotation, final CanyonShapeConfiguration shape) {
        super(probability, y, yScale, lavaLevel, debugSettings, replaceable);
        this.verticalRotation = verticalRotation;
        this.shape = shape;
    }
    
    public CanyonCarverConfiguration(final CarverConfiguration config, final FloatProvider verticalRotation, final CanyonShapeConfiguration shape) {
        this(config.probability, config.y, config.yScale, config.lavaLevel, config.debugSettings, config.replaceable, verticalRotation, shape);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CarverConfiguration.CODEC.forGetter(canyonCarverConfiguration -> canyonCarverConfiguration), FloatProvider.CODEC.fieldOf("vertical_rotation").forGetter(canyonCarverConfiguration -> canyonCarverConfiguration.verticalRotation), CanyonShapeConfiguration.CODEC.fieldOf("shape").forGetter(canyonCarverConfiguration -> canyonCarverConfiguration.shape)).apply(instance, CanyonCarverConfiguration::new));
    }
    
    public static class CanyonShapeConfiguration
    {
        public static final Codec<CanyonShapeConfiguration> CODEC;
        public final FloatProvider distanceFactor;
        public final FloatProvider thickness;
        public final int widthSmoothness;
        public final FloatProvider horizontalRadiusFactor;
        public final float verticalRadiusDefaultFactor;
        public final float verticalRadiusCenterFactor;
        
        public CanyonShapeConfiguration(final FloatProvider distanceFactor, final FloatProvider thickness, final int widthSmoothness, final FloatProvider horizontalRadiusFactor, final float verticalRadiusDefaultFactor, final float verticalRadiusCenterFactor) {
            this.widthSmoothness = widthSmoothness;
            this.horizontalRadiusFactor = horizontalRadiusFactor;
            this.verticalRadiusDefaultFactor = verticalRadiusDefaultFactor;
            this.verticalRadiusCenterFactor = verticalRadiusCenterFactor;
            this.distanceFactor = distanceFactor;
            this.thickness = thickness;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(FloatProvider.CODEC.fieldOf("distance_factor").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.distanceFactor), FloatProvider.CODEC.fieldOf("thickness").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.thickness), ExtraCodecs.POSITIVE_INT.fieldOf("width_smoothness").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.widthSmoothness), FloatProvider.CODEC.fieldOf("horizontal_radius_factor").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.horizontalRadiusFactor), Codec.FLOAT.fieldOf("vertical_radius_default_factor").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.verticalRadiusDefaultFactor), Codec.FLOAT.fieldOf("vertical_radius_center_factor").forGetter(canyonShapeConfiguration -> canyonShapeConfiguration.verticalRadiusCenterFactor)).apply(instance, CanyonShapeConfiguration::new));
        }
    }
}
