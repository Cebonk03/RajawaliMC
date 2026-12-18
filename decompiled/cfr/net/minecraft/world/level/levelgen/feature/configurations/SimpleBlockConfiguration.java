/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record SimpleBlockConfiguration(BlockStateProvider toPlace, boolean scheduleTick) implements FeatureConfiguration
{
    public static final Codec<SimpleBlockConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("to_place")).forGetter(config -> config.toPlace), Codec.BOOL.optionalFieldOf("schedule_tick", false).forGetter(simpleBlockConfiguration -> simpleBlockConfiguration.scheduleTick)).apply((Applicative<SimpleBlockConfiguration, ?>)instance, SimpleBlockConfiguration::new));
    private static transient /* synthetic */ String dtQAIZtyfb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleBlockConfiguration(BlockStateProvider toPlace) {
        this(toPlace, false);
    }
}

