// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.HashMap;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.Block;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class BlackstoneReplaceProcessor extends StructureProcessor
{
    public static final MapCodec<BlackstoneReplaceProcessor> CODEC;
    public static final BlackstoneReplaceProcessor INSTANCE;
    private final Map<Block, Block> replacements;
    
    private BlackstoneReplaceProcessor() {
        this.replacements = Util.make((Map<Block, Block>)Maps.newHashMap(), map -> {
            map.put(Blocks.COBBLESTONE, Blocks.BLACKSTONE);
            map.put(Blocks.MOSSY_COBBLESTONE, Blocks.BLACKSTONE);
            map.put(Blocks.STONE, Blocks.POLISHED_BLACKSTONE);
            map.put(Blocks.STONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS);
            map.put(Blocks.MOSSY_STONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS);
            map.put(Blocks.COBBLESTONE_STAIRS, Blocks.BLACKSTONE_STAIRS);
            map.put(Blocks.MOSSY_COBBLESTONE_STAIRS, Blocks.BLACKSTONE_STAIRS);
            map.put(Blocks.STONE_STAIRS, Blocks.POLISHED_BLACKSTONE_STAIRS);
            map.put(Blocks.STONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
            map.put(Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
            map.put(Blocks.COBBLESTONE_SLAB, Blocks.BLACKSTONE_SLAB);
            map.put(Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.BLACKSTONE_SLAB);
            map.put(Blocks.SMOOTH_STONE_SLAB, Blocks.POLISHED_BLACKSTONE_SLAB);
            map.put(Blocks.STONE_SLAB, Blocks.POLISHED_BLACKSTONE_SLAB);
            map.put(Blocks.STONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
            map.put(Blocks.MOSSY_STONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
            map.put(Blocks.STONE_BRICK_WALL, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
            map.put(Blocks.MOSSY_STONE_BRICK_WALL, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
            map.put(Blocks.COBBLESTONE_WALL, Blocks.BLACKSTONE_WALL);
            map.put(Blocks.MOSSY_COBBLESTONE_WALL, Blocks.BLACKSTONE_WALL);
            map.put(Blocks.CHISELED_STONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE);
            map.put(Blocks.CRACKED_STONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
            map.put(Blocks.IRON_BARS, Blocks.IRON_CHAIN);
        });
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final Block block = this.replacements.get(relativeBlockInfo.state().getBlock());
        if (block == null) {
            return relativeBlockInfo;
        }
        final BlockState blockState = relativeBlockInfo.state();
        BlockState blockState2 = block.defaultBlockState();
        if (blockState.hasProperty(StairBlock.FACING)) {
            blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue(StairBlock.FACING, (Direction)blockState.getValue((Property<V>)StairBlock.FACING));
        }
        if (blockState.hasProperty(StairBlock.HALF)) {
            blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue(StairBlock.HALF, (Half)blockState.getValue((Property<V>)StairBlock.HALF));
        }
        if (blockState.hasProperty(SlabBlock.TYPE)) {
            blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue(SlabBlock.TYPE, (SlabType)blockState.getValue((Property<V>)SlabBlock.TYPE));
        }
        return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), blockState2, relativeBlockInfo.nbt());
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.BLACKSTONE_REPLACE;
    }
    
    static {
        CODEC = MapCodec.unit(() -> BlackstoneReplaceProcessor.INSTANCE);
        INSTANCE = new BlackstoneReplaceProcessor();
    }
}
