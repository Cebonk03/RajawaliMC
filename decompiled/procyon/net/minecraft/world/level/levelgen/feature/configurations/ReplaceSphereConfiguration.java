// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public class ReplaceSphereConfiguration implements FeatureConfiguration
{
    public static final Codec<ReplaceSphereConfiguration> CODEC;
    public final BlockState targetState;
    public final BlockState replaceState;
    private final IntProvider radius;
    
    public ReplaceSphereConfiguration(final BlockState targetState, final BlockState replaceState, final IntProvider radius) {
        this.targetState = targetState;
        this.replaceState = replaceState;
        this.radius = radius;
    }
    
    public IntProvider radius() {
        return this.radius;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockState.CODEC.fieldOf("target").forGetter(config -> config.targetState), BlockState.CODEC.fieldOf("state").forGetter(config -> config.replaceState), IntProvider.codec(0, 12).fieldOf("radius").forGetter(config -> config.radius)).apply(instance, ReplaceSphereConfiguration::new));
    }
}
