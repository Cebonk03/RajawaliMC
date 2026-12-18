// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.Codec;

public class CountConfiguration implements FeatureConfiguration
{
    public static final Codec<CountConfiguration> CODEC;
    private final IntProvider count;
    
    public CountConfiguration(final int count) {
        this.count = ConstantInt.of(count);
    }
    
    public CountConfiguration(final IntProvider count) {
        this.count = count;
    }
    
    public IntProvider count() {
        return this.count;
    }
    
    static {
        CODEC = IntProvider.codec(0, 256).fieldOf("count").xmap((Function<? super IntProvider, ? extends CountConfiguration>)CountConfiguration::new, (Function<? super CountConfiguration, ? extends IntProvider>)CountConfiguration::count).codec();
    }
}
