// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;

public class CarverConfiguration extends ProbabilityFeatureConfiguration
{
    public static final MapCodec<CarverConfiguration> CODEC;
    public final HeightProvider y;
    public final FloatProvider yScale;
    public final VerticalAnchor lavaLevel;
    public final CarverDebugSettings debugSettings;
    public final HolderSet<Block> replaceable;
    
    public CarverConfiguration(final float probability, final HeightProvider y, final FloatProvider yScale, final VerticalAnchor lavaLevel, final CarverDebugSettings debugSettings, final HolderSet<Block> replaceable) {
        super(probability);
        this.y = y;
        this.yScale = yScale;
        this.lavaLevel = lavaLevel;
        this.debugSettings = debugSettings;
        this.replaceable = replaceable;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(carverConfiguration -> carverConfiguration.probability), HeightProvider.CODEC.fieldOf("y").forGetter(carverConfiguration -> carverConfiguration.y), FloatProvider.CODEC.fieldOf("yScale").forGetter(carverConfiguration -> carverConfiguration.yScale), VerticalAnchor.CODEC.fieldOf("lava_level").forGetter(carverConfiguration -> carverConfiguration.lavaLevel), CarverDebugSettings.CODEC.optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT).forGetter(carverConfiguration -> carverConfiguration.debugSettings), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("replaceable").forGetter(carverConfiguration -> carverConfiguration.replaceable)).apply(instance, CarverConfiguration::new));
    }
}
