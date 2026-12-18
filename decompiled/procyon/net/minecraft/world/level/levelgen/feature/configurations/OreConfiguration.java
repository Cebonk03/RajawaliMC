// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import java.util.List;
import com.mojang.serialization.Codec;

public class OreConfiguration implements FeatureConfiguration
{
    public static final Codec<OreConfiguration> CODEC;
    public final List<TargetBlockState> targetStates;
    public final int size;
    public final float discardChanceOnAirExposure;
    
    public OreConfiguration(final List<TargetBlockState> targetStates, final int size, final float discardChanceOnAirExposure) {
        this.size = size;
        this.targetStates = targetStates;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }
    
    public OreConfiguration(final List<TargetBlockState> targetStates, final int size) {
        this(targetStates, size, 0.0f);
    }
    
    public OreConfiguration(final RuleTest target, final BlockState state, final int size, final float discardChanceOnAirExposure) {
        this(ImmutableList.of(new TargetBlockState(target, state)), size, discardChanceOnAirExposure);
    }
    
    public OreConfiguration(final RuleTest target, final BlockState state, final int size) {
        this(ImmutableList.of(new TargetBlockState(target, state)), size, 0.0f);
    }
    
    public static TargetBlockState target(final RuleTest target, final BlockState state) {
        return new TargetBlockState(target, state);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.list(TargetBlockState.CODEC).fieldOf("targets").forGetter(config -> config.targetStates), Codec.intRange(0, 64).fieldOf("size").forGetter(config -> config.size), Codec.floatRange(0.0f, 1.0f).fieldOf("discard_chance_on_air_exposure").forGetter(config -> config.discardChanceOnAirExposure)).apply(instance, OreConfiguration::new));
    }
    
    public static class TargetBlockState
    {
        public static final Codec<TargetBlockState> CODEC;
        public final RuleTest target;
        public final BlockState state;
        
        TargetBlockState(final RuleTest target, final BlockState state) {
            this.target = target;
            this.state = state;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RuleTest.CODEC.fieldOf("target").forGetter(state -> state.target), BlockState.CODEC.fieldOf("state").forGetter(state -> state.state)).apply(instance, TargetBlockState::new));
        }
    }
}
