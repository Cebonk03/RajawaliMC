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
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record RuleBasedBlockStateProvider(BlockStateProvider fallback, List<Rule> rules) {
    public static final Codec<RuleBasedBlockStateProvider> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("fallback")).forGetter(RuleBasedBlockStateProvider::fallback), ((MapCodec)Rule.CODEC.listOf().fieldOf("rules")).forGetter(RuleBasedBlockStateProvider::rules)).apply((Applicative<RuleBasedBlockStateProvider, ?>)instance, RuleBasedBlockStateProvider::new));
    private static transient /* synthetic */ String poMriMcmDD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static RuleBasedBlockStateProvider simple(BlockStateProvider fallback) {
        return new RuleBasedBlockStateProvider(fallback, List.of());
    }

    public static RuleBasedBlockStateProvider simple(Block block) {
        return RuleBasedBlockStateProvider.simple(BlockStateProvider.simple(block));
    }

    public BlockState getState(WorldGenLevel level, RandomSource random, BlockPos pos) {
        for (Rule rule : this.rules) {
            if (!rule.ifTrue().test(level, pos)) continue;
            return rule.then().getState(random, pos);
        }
        return this.fallback.getState(random, pos);
    }

    public record Rule(BlockPredicate ifTrue, BlockStateProvider then) {
        public static final Codec<Rule> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockPredicate.CODEC.fieldOf("if_true")).forGetter(Rule::ifTrue), ((MapCodec)BlockStateProvider.CODEC.fieldOf("then")).forGetter(Rule::then)).apply((Applicative<Rule, ?>)instance, Rule::new));
        private static transient /* synthetic */ String jUAbwuWPWy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

