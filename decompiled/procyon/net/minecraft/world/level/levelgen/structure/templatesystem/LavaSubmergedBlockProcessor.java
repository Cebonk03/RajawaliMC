// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import com.mojang.serialization.MapCodec;

public class LavaSubmergedBlockProcessor extends StructureProcessor
{
    public static final MapCodec<LavaSubmergedBlockProcessor> CODEC;
    public static final LavaSubmergedBlockProcessor INSTANCE;
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final BlockPos blockPos = relativeBlockInfo.pos();
        final boolean isLava = level.getBlockState(blockPos).is(Blocks.LAVA);
        return (isLava && !Block.isShapeFullBlock(relativeBlockInfo.state().getShape(level, blockPos))) ? new StructureTemplate.StructureBlockInfo(blockPos, Blocks.LAVA.defaultBlockState(), relativeBlockInfo.nbt()) : relativeBlockInfo;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.LAVA_SUBMERGED_BLOCK;
    }
    
    static {
        CODEC = MapCodec.unit(() -> LavaSubmergedBlockProcessor.INSTANCE);
        INSTANCE = new LavaSubmergedBlockProcessor();
    }
}
