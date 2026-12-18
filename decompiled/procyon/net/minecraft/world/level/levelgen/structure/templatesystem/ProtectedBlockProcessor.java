// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;

public class ProtectedBlockProcessor extends StructureProcessor
{
    public final TagKey<Block> cannotReplace;
    public static final MapCodec<ProtectedBlockProcessor> CODEC;
    
    public ProtectedBlockProcessor(final TagKey<Block> cannotReplace) {
        this.cannotReplace = cannotReplace;
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        return Feature.isReplaceable(this.cannotReplace).test(level.getBlockState(relativeBlockInfo.pos())) ? relativeBlockInfo : null;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.PROTECTED_BLOCKS;
    }
    
    static {
        CODEC = TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).xmap((Function<? super TagKey<Object>, ? extends ProtectedBlockProcessor>)ProtectedBlockProcessor::new, protectedBlockProcessor -> protectedBlockProcessor.cannotReplace).fieldOf("value");
    }
}
