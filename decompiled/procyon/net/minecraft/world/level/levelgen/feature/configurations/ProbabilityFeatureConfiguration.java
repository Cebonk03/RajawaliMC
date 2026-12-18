// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class ProbabilityFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<ProbabilityFeatureConfiguration> CODEC;
    public final float probability;
    
    public ProbabilityFeatureConfiguration(final float probability) {
        this.probability = probability;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(config -> config.probability)).apply(instance, ProbabilityFeatureConfiguration::new));
    }
}
