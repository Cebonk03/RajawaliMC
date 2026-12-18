// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Function;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import java.util.Collection;
import java.util.List;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;

public class RuleProcessor extends StructureProcessor
{
    public static final MapCodec<RuleProcessor> CODEC;
    private final ImmutableList<ProcessorRule> rules;
    
    public RuleProcessor(final List<? extends ProcessorRule> rules) {
        this.rules = ImmutableList.copyOf((Collection<? extends ProcessorRule>)rules);
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final RandomSource randomSource = RandomSource.create(Mth.getSeed(relativeBlockInfo.pos()));
        final BlockState blockState = level.getBlockState(relativeBlockInfo.pos());
        for (final ProcessorRule processorRule : this.rules) {
            if (processorRule.test(relativeBlockInfo.state(), blockState, blockInfo.pos(), relativeBlockInfo.pos(), pos, randomSource)) {
                return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), processorRule.getOutputState(), processorRule.getOutputTag(randomSource, relativeBlockInfo.nbt()));
            }
        }
        return relativeBlockInfo;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.RULE;
    }
    
    static {
        CODEC = ProcessorRule.CODEC.listOf().fieldOf("rules").xmap((Function<? super List<ProcessorRule>, ? extends RuleProcessor>)RuleProcessor::new, ruleProcessor -> ruleProcessor.rules);
    }
}
