// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.Codec;

public class ColumnFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<ColumnFeatureConfiguration> CODEC;
    private final IntProvider reach;
    private final IntProvider height;
    
    public ColumnFeatureConfiguration(final IntProvider reach, final IntProvider height) {
        this.reach = reach;
        this.height = height;
    }
    
    public IntProvider reach() {
        return this.reach;
    }
    
    public IntProvider height() {
        return this.height;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(IntProvider.codec(0, 3).fieldOf("reach").forGetter(config -> config.reach), IntProvider.codec(1, 10).fieldOf("height").forGetter(config -> config.height)).apply(instance, ColumnFeatureConfiguration::new));
    }
}
