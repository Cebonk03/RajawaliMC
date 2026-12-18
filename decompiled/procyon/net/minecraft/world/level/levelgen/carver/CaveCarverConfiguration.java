// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.util.valueproviders.FloatProvider;
import com.mojang.serialization.Codec;

public class CaveCarverConfiguration extends CarverConfiguration
{
    public static final Codec<CaveCarverConfiguration> CODEC;
    public final FloatProvider horizontalRadiusMultiplier;
    public final FloatProvider verticalRadiusMultiplier;
    final FloatProvider floorLevel;
    
    public CaveCarverConfiguration(final float probability, final HeightProvider y, final FloatProvider yScale, final VerticalAnchor lavaLevel, final CarverDebugSettings debugSettings, final HolderSet<Block> replaceable, final FloatProvider horizontalRadiusMultiplier, final FloatProvider verticalRadiusMultiplier, final FloatProvider floorLevel) {
        super(probability, y, yScale, lavaLevel, debugSettings, replaceable);
        this.horizontalRadiusMultiplier = horizontalRadiusMultiplier;
        this.verticalRadiusMultiplier = verticalRadiusMultiplier;
        this.floorLevel = floorLevel;
    }
    
    public CaveCarverConfiguration(final float probability, final HeightProvider y, final FloatProvider yScale, final VerticalAnchor lavaLevel, final HolderSet<Block> replaceable, final FloatProvider horizontalRadiusMultiplier, final FloatProvider verticalRadiusMultiplier, final FloatProvider floorLevel) {
        this(probability, y, yScale, lavaLevel, CarverDebugSettings.DEFAULT, replaceable, horizontalRadiusMultiplier, verticalRadiusMultiplier, floorLevel);
    }
    
    public CaveCarverConfiguration(final CarverConfiguration config, final FloatProvider horizontalRadiusMultiplier, final FloatProvider verticalRadiusMultiplier, final FloatProvider floorLevel) {
        this(config.probability, config.y, config.yScale, config.lavaLevel, config.debugSettings, config.replaceable, horizontalRadiusMultiplier, verticalRadiusMultiplier, floorLevel);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CarverConfiguration.CODEC.forGetter(caveCarverConfiguration -> caveCarverConfiguration), FloatProvider.CODEC.fieldOf("horizontal_radius_multiplier").forGetter(caveCarverConfiguration -> caveCarverConfiguration.horizontalRadiusMultiplier), FloatProvider.CODEC.fieldOf("vertical_radius_multiplier").forGetter(caveCarverConfiguration -> caveCarverConfiguration.verticalRadiusMultiplier), FloatProvider.codec(-1.0f, 1.0f).fieldOf("floor_level").forGetter(caveCarverConfiguration -> caveCarverConfiguration.floorLevel)).apply(instance, CaveCarverConfiguration::new));
    }
}
