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
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockStateMatchTest;

public class ReplaceBlockConfiguration
implements FeatureConfiguration {
    public static final Codec<ReplaceBlockConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.list(OreConfiguration.TargetBlockState.CODEC).fieldOf("targets")).forGetter(config -> config.targetStates)).apply((Applicative<ReplaceBlockConfiguration, ?>)instance, ReplaceBlockConfiguration::new));
    public final List<OreConfiguration.TargetBlockState> targetStates;
    private static transient /* synthetic */ String iZvWdLMnfz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ReplaceBlockConfiguration(BlockState targetState, BlockState state) {
        this(ImmutableList.of(OreConfiguration.target(new BlockStateMatchTest(targetState), state)));
    }

    public ReplaceBlockConfiguration(List<OreConfiguration.TargetBlockState> targetStates) {
        this.targetStates = targetStates;
    }
}

