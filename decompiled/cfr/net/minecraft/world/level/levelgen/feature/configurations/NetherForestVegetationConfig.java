/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class NetherForestVegetationConfig
extends BlockPileConfiguration {
    public static final Codec<NetherForestVegetationConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("state_provider")).forGetter(config -> config.stateProvider), ((MapCodec)ExtraCodecs.POSITIVE_INT.fieldOf("spread_width")).forGetter(config -> config.spreadWidth), ((MapCodec)ExtraCodecs.POSITIVE_INT.fieldOf("spread_height")).forGetter(config -> config.spreadHeight)).apply((Applicative<NetherForestVegetationConfig, ?>)instance, NetherForestVegetationConfig::new));
    public final int spreadWidth;
    public final int spreadHeight;
    private static transient /* synthetic */ String DsSzgXvwGt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NetherForestVegetationConfig(BlockStateProvider stateProvider, int spreadWidth, int spreadHeight) {
        super(stateProvider);
        this.spreadWidth = spreadWidth;
        this.spreadHeight = spreadHeight;
    }
}

