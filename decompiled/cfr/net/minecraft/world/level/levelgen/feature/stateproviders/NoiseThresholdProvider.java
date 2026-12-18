/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseThresholdProvider
extends NoiseBasedStateProvider {
    public static final MapCodec<NoiseThresholdProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> NoiseThresholdProvider.noiseCodec(instance).and(instance.group(((MapCodec)Codec.floatRange(-1.0f, 1.0f).fieldOf("threshold")).forGetter(provider -> Float.valueOf(provider.threshold)), ((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("high_chance")).forGetter(provider -> Float.valueOf(provider.highChance)), ((MapCodec)BlockState.CODEC.fieldOf("default_state")).forGetter(provider -> provider.defaultState), ((MapCodec)ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("low_states")).forGetter(provider -> provider.lowStates), ((MapCodec)ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("high_states")).forGetter(provider -> provider.highStates))).apply((Applicative<NoiseThresholdProvider, ?>)instance, NoiseThresholdProvider::new));
    private final float threshold;
    private final float highChance;
    private final BlockState defaultState;
    private final List<BlockState> lowStates;
    private final List<BlockState> highStates;
    private static transient /* synthetic */ String NDIEYvPzaU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NoiseThresholdProvider(long seed, NormalNoise.NoiseParameters parameters, float scale, float threshold, float highChance, BlockState defaultState, List<BlockState> lowStates, List<BlockState> highStates) {
        super(seed, parameters, scale);
        this.threshold = threshold;
        this.highChance = highChance;
        this.defaultState = defaultState;
        this.lowStates = lowStates;
        this.highStates = highStates;
    }

    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.NOISE_THRESHOLD_PROVIDER;
    }

    @Override
    public BlockState getState(RandomSource random, BlockPos pos) {
        double noiseValue = this.getNoiseValue(pos, this.scale);
        if (noiseValue < (double)this.threshold) {
            return Util.getRandom(this.lowStates, random);
        }
        return random.nextFloat() < this.highChance ? Util.getRandom(this.highStates, random) : this.defaultState;
    }
}

