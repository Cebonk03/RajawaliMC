// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public interface StructureProcessorType<P extends StructureProcessor>
{
    public static final Codec<StructureProcessor> SINGLE_CODEC = BuiltInRegistries.STRUCTURE_PROCESSOR.byNameCodec().dispatch("processor_type", (Function<? super StructureProcessor, ? extends StructureProcessorType<?>>)StructureProcessor::getType, (Function<? super StructureProcessorType<?>, ? extends MapCodec<? extends StructureProcessor>>)StructureProcessorType::codec);
    public static final Codec<StructureProcessorList> LIST_OBJECT_CODEC = StructureProcessorType.SINGLE_CODEC.listOf().xmap((Function<? super List<StructureProcessor>, ? extends StructureProcessorList>)StructureProcessorList::new, (Function<? super StructureProcessorList, ? extends List<StructureProcessor>>)StructureProcessorList::list);
    public static final Codec<StructureProcessorList> DIRECT_CODEC = Codec.withAlternative(StructureProcessorType.LIST_OBJECT_CODEC.fieldOf("processors").codec(), StructureProcessorType.LIST_OBJECT_CODEC);
    public static final Codec<Holder<StructureProcessorList>> LIST_CODEC = RegistryFileCodec.create(Registries.PROCESSOR_LIST, StructureProcessorType.DIRECT_CODEC);
    public static final StructureProcessorType<BlockIgnoreProcessor> BLOCK_IGNORE = register("block_ignore", BlockIgnoreProcessor.CODEC);
    public static final StructureProcessorType<BlockRotProcessor> BLOCK_ROT = register("block_rot", BlockRotProcessor.CODEC);
    public static final StructureProcessorType<GravityProcessor> GRAVITY = register("gravity", GravityProcessor.CODEC);
    public static final StructureProcessorType<JigsawReplacementProcessor> JIGSAW_REPLACEMENT = register("jigsaw_replacement", JigsawReplacementProcessor.CODEC);
    public static final StructureProcessorType<RuleProcessor> RULE = register("rule", RuleProcessor.CODEC);
    public static final StructureProcessorType<NopProcessor> NOP = register("nop", NopProcessor.CODEC);
    public static final StructureProcessorType<BlockAgeProcessor> BLOCK_AGE = register("block_age", BlockAgeProcessor.CODEC);
    public static final StructureProcessorType<BlackstoneReplaceProcessor> BLACKSTONE_REPLACE = register("blackstone_replace", BlackstoneReplaceProcessor.CODEC);
    public static final StructureProcessorType<LavaSubmergedBlockProcessor> LAVA_SUBMERGED_BLOCK = register("lava_submerged_block", LavaSubmergedBlockProcessor.CODEC);
    public static final StructureProcessorType<ProtectedBlockProcessor> PROTECTED_BLOCKS = register("protected_blocks", ProtectedBlockProcessor.CODEC);
    public static final StructureProcessorType<CappedProcessor> CAPPED = register("capped", CappedProcessor.CODEC);
    
    MapCodec<P> codec();
    
    default <P extends StructureProcessor> StructureProcessorType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, name, () -> codec);
    }
}
