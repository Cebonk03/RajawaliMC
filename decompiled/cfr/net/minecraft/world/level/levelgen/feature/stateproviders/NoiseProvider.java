/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseProvider
extends NoiseBasedStateProvider {
    public static final MapCodec<NoiseProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> NoiseProvider.noiseProviderCodec(instance).apply((Applicative)instance, NoiseProvider::new));
    protected final List<BlockState> states;
    private static transient /* synthetic */ String QXbFYpqjrz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected static <P extends NoiseProvider> Products.P4<RecordCodecBuilder.Mu<P>, Long, NormalNoise.NoiseParameters, Float, List<BlockState>> noiseProviderCodec(RecordCodecBuilder.Instance<P> instance) {
        return NoiseProvider.noiseCodec(instance).and(((MapCodec)ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("states")).forGetter(noiseProvider -> noiseProvider.states));
    }

    public NoiseProvider(long seed, NormalNoise.NoiseParameters parameters, float scale, List<BlockState> states) {
        super(seed, parameters, scale);
        this.states = states;
    }

    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.NOISE_PROVIDER;
    }

    @Override
    public BlockState getState(RandomSource random, BlockPos pos) {
        return this.getRandomState(this.states, pos, this.scale);
    }

    protected BlockState getRandomState(List<BlockState> possibleStates, BlockPos pos, double delta) {
        double noiseValue = this.getNoiseValue(pos, delta);
        return this.getRandomState(possibleStates, noiseValue);
    }

    protected BlockState getRandomState(List<BlockState> possibleStates, double delta) {
        double d = Mth.clamp((1.0 + delta) / 2.0, 0.0, 0.9999);
        return possibleStates.get((int)(d * (double)possibleStates.size()));
    }
}

