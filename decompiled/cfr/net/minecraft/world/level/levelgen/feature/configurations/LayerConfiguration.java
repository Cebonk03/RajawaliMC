/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class LayerConfiguration
implements FeatureConfiguration {
    public static final Codec<LayerConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.intRange(0, 4064).fieldOf("height")).forGetter(config -> config.height), ((MapCodec)BlockState.CODEC.fieldOf("state")).forGetter(config -> config.state)).apply((Applicative<LayerConfiguration, ?>)instance, LayerConfiguration::new));
    public final int height;
    public final BlockState state;
    private static transient /* synthetic */ String aFJHXgkZBt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LayerConfiguration(int height, BlockState state) {
        this.height = height;
        this.state = state;
    }
}

