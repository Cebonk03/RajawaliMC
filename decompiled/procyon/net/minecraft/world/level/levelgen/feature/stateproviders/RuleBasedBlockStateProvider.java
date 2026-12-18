// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.Codec;
import java.util.List;

record RuleBasedBlockStateProvider(BlockStateProvider fallback, List<Rule> rules) {
    public static final Codec<RuleBasedBlockStateProvider> CODEC;
    
    public static RuleBasedBlockStateProvider simple(final BlockStateProvider fallback) {
        return new RuleBasedBlockStateProvider(fallback, List.of());
    }
    
    public static RuleBasedBlockStateProvider simple(final Block block) {
        return simple(BlockStateProvider.simple(block));
    }
    
    public BlockState getState(final WorldGenLevel level, final RandomSource random, final BlockPos pos) {
        for (final Rule rule : this.rules) {
            if (rule.ifTrue().test(level, pos)) {
                return rule.then().getState(random, pos);
            }
        }
        return this.fallback.getState(random, pos);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("fallback").forGetter(RuleBasedBlockStateProvider::fallback), Rule.CODEC.listOf().fieldOf("rules").forGetter(RuleBasedBlockStateProvider::rules)).apply(instance, RuleBasedBlockStateProvider::new));
    }
    
    record Rule(BlockPredicate ifTrue, BlockStateProvider then) {
        public static final Codec<Rule> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockPredicate.CODEC.fieldOf("if_true").forGetter(Rule::ifTrue), BlockStateProvider.CODEC.fieldOf("then").forGetter(Rule::then)).apply(instance, Rule::new));
        }
    }
}
