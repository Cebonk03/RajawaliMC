/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class BlockStateConfiguration
implements FeatureConfiguration {
    public static final Codec<BlockStateConfiguration> CODEC = ((MapCodec)BlockState.CODEC.fieldOf("state")).xmap(BlockStateConfiguration::new, config -> config.state).codec();
    public final BlockState state;
    private static transient /* synthetic */ String MsWiJkQAvp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockStateConfiguration(BlockState state) {
        this.state = state;
    }
}

