// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.List;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

public abstract class StructureProcessor
{
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        return relativeBlockInfo;
    }
    
    protected abstract StructureProcessorType<?> getType();
    
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(final ServerLevelAccessor level, final BlockPos offset, final BlockPos pos, final List<StructureTemplate.StructureBlockInfo> originalBlockInfos, final List<StructureTemplate.StructureBlockInfo> processedBlockInfos, final StructurePlaceSettings settings) {
        return processedBlockInfos;
    }
}
