/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record BlockColumnConfiguration(List<Layer> layers, Direction direction, BlockPredicate allowedPlacement, boolean prioritizeTip) implements FeatureConfiguration
{
    public static final Codec<BlockColumnConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Layer.CODEC.listOf().fieldOf("layers")).forGetter(BlockColumnConfiguration::layers), ((MapCodec)Direction.CODEC.fieldOf("direction")).forGetter(BlockColumnConfiguration::direction), ((MapCodec)BlockPredicate.CODEC.fieldOf("allowed_placement")).forGetter(BlockColumnConfiguration::allowedPlacement), ((MapCodec)Codec.BOOL.fieldOf("prioritize_tip")).forGetter(BlockColumnConfiguration::prioritizeTip)).apply((Applicative<BlockColumnConfiguration, ?>)instance, BlockColumnConfiguration::new));
    private static transient /* synthetic */ String drXloRrqIg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Layer layer(IntProvider height, BlockStateProvider state) {
        return new Layer(height, state);
    }

    public static BlockColumnConfiguration simple(IntProvider height, BlockStateProvider state) {
        return new BlockColumnConfiguration(List.of(BlockColumnConfiguration.layer(height, state)), Direction.UP, BlockPredicate.ONLY_IN_AIR_PREDICATE, false);
    }

    public record Layer(IntProvider height, BlockStateProvider state) {
        public static final Codec<Layer> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)IntProvider.NON_NEGATIVE_CODEC.fieldOf("height")).forGetter(Layer::height), ((MapCodec)BlockStateProvider.CODEC.fieldOf("provider")).forGetter(Layer::state)).apply((Applicative<Layer, ?>)instance, Layer::new));
        private static transient /* synthetic */ String IfKrMBtzDP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

