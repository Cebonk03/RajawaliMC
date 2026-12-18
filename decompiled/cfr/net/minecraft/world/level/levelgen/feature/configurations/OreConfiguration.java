/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

public class OreConfiguration
implements FeatureConfiguration {
    public static final Codec<OreConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.list(TargetBlockState.CODEC).fieldOf("targets")).forGetter(config -> config.targetStates), ((MapCodec)Codec.intRange(0, 64).fieldOf("size")).forGetter(config -> config.size), ((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("discard_chance_on_air_exposure")).forGetter(config -> Float.valueOf(config.discardChanceOnAirExposure))).apply((Applicative<OreConfiguration, ?>)instance, OreConfiguration::new));
    public final List<TargetBlockState> targetStates;
    public final int size;
    public final float discardChanceOnAirExposure;
    private static transient /* synthetic */ String MmrZloABZs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public OreConfiguration(List<TargetBlockState> targetStates, int size, float discardChanceOnAirExposure) {
        this.size = size;
        this.targetStates = targetStates;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    public OreConfiguration(List<TargetBlockState> targetStates, int size) {
        this(targetStates, size, 0.0f);
    }

    public OreConfiguration(RuleTest target, BlockState state, int size, float discardChanceOnAirExposure) {
        this(ImmutableList.of(new TargetBlockState(target, state)), size, discardChanceOnAirExposure);
    }

    public OreConfiguration(RuleTest target, BlockState state, int size) {
        this(ImmutableList.of(new TargetBlockState(target, state)), size, 0.0f);
    }

    public static TargetBlockState target(RuleTest target, BlockState state) {
        return new TargetBlockState(target, state);
    }

    public static class TargetBlockState {
        public static final Codec<TargetBlockState> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)RuleTest.CODEC.fieldOf("target")).forGetter(state -> state.target), ((MapCodec)BlockState.CODEC.fieldOf("state")).forGetter(state -> state.state)).apply((Applicative<TargetBlockState, ?>)instance, TargetBlockState::new));
        public final RuleTest target;
        public final BlockState state;
        private static transient /* synthetic */ String skYHFDszyD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        TargetBlockState(RuleTest target, BlockState state) {
            this.target = target;
            this.state = state;
        }
    }
}

