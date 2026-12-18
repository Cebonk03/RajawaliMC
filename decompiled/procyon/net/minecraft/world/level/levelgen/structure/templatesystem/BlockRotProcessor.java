// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

public class BlockRotProcessor extends StructureProcessor
{
    public static final MapCodec<BlockRotProcessor> CODEC;
    private final Optional<HolderSet<Block>> rottableBlocks;
    private final float integrity;
    
    public BlockRotProcessor(final HolderSet<Block> rottableBlocks, final float integrity) {
        this(Optional.of(rottableBlocks), integrity);
    }
    
    public BlockRotProcessor(final float integrity) {
        this(Optional.empty(), integrity);
    }
    
    private BlockRotProcessor(final Optional<HolderSet<Block>> rottableBlocks, final float integrity) {
        this.integrity = integrity;
        this.rottableBlocks = rottableBlocks;
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final RandomSource random = settings.getRandom(relativeBlockInfo.pos());
        return ((!this.rottableBlocks.isPresent() || blockInfo.state().is(this.rottableBlocks.get())) && random.nextFloat() > this.integrity) ? null : relativeBlockInfo;
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.BLOCK_ROT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).optionalFieldOf("rottable_blocks").forGetter(blockRotProcessor -> blockRotProcessor.rottableBlocks), Codec.floatRange(0.0f, 1.0f).fieldOf("integrity").forGetter(blockRotProcessor -> blockRotProcessor.integrity)).apply(instance, BlockRotProcessor::new));
    }
}
