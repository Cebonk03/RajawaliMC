// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.world.level.LevelReader;
import java.util.stream.IntStream;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class CappedProcessor extends StructureProcessor
{
    public static final MapCodec<CappedProcessor> CODEC;
    private final StructureProcessor delegate;
    private final IntProvider limit;
    
    public CappedProcessor(final StructureProcessor delegate, final IntProvider limit) {
        this.delegate = delegate;
        this.limit = limit;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.CAPPED;
    }
    
    @Override
    public final List<StructureTemplate.StructureBlockInfo> finalizeProcessing(final ServerLevelAccessor level, final BlockPos offset, final BlockPos pos, final List<StructureTemplate.StructureBlockInfo> originalBlockInfos, final List<StructureTemplate.StructureBlockInfo> processedBlockInfos, final StructurePlaceSettings settings) {
        if (this.limit.getMaxValue() == 0 || processedBlockInfos.isEmpty()) {
            return processedBlockInfos;
        }
        if (originalBlockInfos.size() != processedBlockInfos.size()) {
            Util.logAndPauseIfInIde("Original block info list not in sync with processed list, skipping processing. Original size: " + originalBlockInfos.size() + ", Processed size: " + processedBlockInfos.size());
            return processedBlockInfos;
        }
        final RandomSource randomSource = RandomSource.create(level.getLevel().getSeed()).forkPositional().at(offset);
        final int min = Math.min(this.limit.sample(randomSource), processedBlockInfos.size());
        if (min < 1) {
            return processedBlockInfos;
        }
        final IntArrayList list = Util.toShuffledList(IntStream.range(0, processedBlockInfos.size()), randomSource);
        final IntIterator intIterator = list.intIterator();
        int i = 0;
        while (intIterator.hasNext() && i < min) {
            final int i2 = intIterator.nextInt();
            final StructureTemplate.StructureBlockInfo structureBlockInfo = originalBlockInfos.get(i2);
            final StructureTemplate.StructureBlockInfo structureBlockInfo2 = processedBlockInfos.get(i2);
            final StructureTemplate.StructureBlockInfo structureBlockInfo3 = this.delegate.processBlock(level, offset, pos, structureBlockInfo, structureBlockInfo2, settings);
            if (structureBlockInfo3 != null && !structureBlockInfo2.equals(structureBlockInfo3)) {
                ++i;
                processedBlockInfos.set(i2, structureBlockInfo3);
            }
        }
        return processedBlockInfos;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(StructureProcessorType.SINGLE_CODEC.fieldOf("delegate").forGetter(processor -> processor.delegate), IntProvider.POSITIVE_CODEC.fieldOf("limit").forGetter(processor -> processor.limit)).apply(instance, CappedProcessor::new));
    }
}
