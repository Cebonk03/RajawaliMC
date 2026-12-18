// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public class LayerConfiguration implements FeatureConfiguration
{
    public static final Codec<LayerConfiguration> CODEC;
    public final int height;
    public final BlockState state;
    
    public LayerConfiguration(final int height, final BlockState state) {
        this.height = height;
        this.state = state;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(0, 4064).fieldOf("height").forGetter(config -> config.height), BlockState.CODEC.fieldOf("state").forGetter(config -> config.state)).apply(instance, LayerConfiguration::new));
    }
}
