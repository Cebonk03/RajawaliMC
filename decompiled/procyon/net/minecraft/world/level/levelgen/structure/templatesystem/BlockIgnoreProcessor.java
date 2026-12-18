// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.world.level.block.Blocks;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import java.util.Collection;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;

public class BlockIgnoreProcessor extends StructureProcessor
{
    public static final MapCodec<BlockIgnoreProcessor> CODEC;
    public static final BlockIgnoreProcessor STRUCTURE_BLOCK;
    public static final BlockIgnoreProcessor AIR;
    public static final BlockIgnoreProcessor STRUCTURE_AND_AIR;
    private final ImmutableList<Block> toIgnore;
    
    public BlockIgnoreProcessor(final List<Block> ignoredBlocks) {
        this.toIgnore = ImmutableList.copyOf((Collection<? extends Block>)ignoredBlocks);
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        return this.toIgnore.contains(relativeBlockInfo.state().getBlock()) ? null : relativeBlockInfo;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.BLOCK_IGNORE;
    }
    
    static {
        CODEC = BlockState.CODEC.xmap((Function<? super BlockState, ?>)BlockBehaviour.BlockStateBase::getBlock, (Function<? super Object, ? extends BlockState>)Block::defaultBlockState).listOf().fieldOf("blocks").xmap((Function<? super List<Object>, ? extends BlockIgnoreProcessor>)BlockIgnoreProcessor::new, blockIgnoreProcessor -> blockIgnoreProcessor.toIgnore);
        STRUCTURE_BLOCK = new BlockIgnoreProcessor(ImmutableList.of(Blocks.STRUCTURE_BLOCK));
        AIR = new BlockIgnoreProcessor(ImmutableList.of(Blocks.AIR));
        STRUCTURE_AND_AIR = new BlockIgnoreProcessor(ImmutableList.of(Blocks.AIR, Blocks.STRUCTURE_BLOCK));
    }
}
