// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class JigsawReplacementProcessor extends StructureProcessor
{
    private static final Logger LOGGER;
    public static final MapCodec<JigsawReplacementProcessor> CODEC;
    public static final JigsawReplacementProcessor INSTANCE;
    
    private JigsawReplacementProcessor() {
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final BlockState blockState = relativeBlockInfo.state();
        if (!blockState.is(Blocks.JIGSAW) || SharedConstants.DEBUG_KEEP_JIGSAW_BLOCKS_DURING_STRUCTURE_GEN) {
            return relativeBlockInfo;
        }
        if (relativeBlockInfo.nbt() == null) {
            JigsawReplacementProcessor.LOGGER.warn("Jigsaw block at {} is missing nbt, will not replace", offset);
            return relativeBlockInfo;
        }
        final String stringOr = relativeBlockInfo.nbt().getStringOr("final_state", "minecraft:air");
        BlockState blockState2;
        try {
            final BlockStateParser.BlockResult blockResult = BlockStateParser.parseForBlock(level.holderLookup((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK), stringOr, true);
            blockState2 = blockResult.blockState();
        }
        catch (final CommandSyntaxException var11) {
            JigsawReplacementProcessor.LOGGER.error("Failed to parse jigsaw replacement state '{}' at {}: {}", stringOr, offset, var11.getMessage());
            return null;
        }
        return blockState2.is(Blocks.STRUCTURE_VOID) ? null : new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), blockState2, null);
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.JIGSAW_REPLACEMENT;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = MapCodec.unit(() -> JigsawReplacementProcessor.INSTANCE);
        INSTANCE = new JigsawReplacementProcessor();
    }
}
