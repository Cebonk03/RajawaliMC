// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import java.util.function.Function;
import java.util.List;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;

public class AncientCityStructurePieces
{
    public static final ResourceKey<StructureTemplatePool> START;
    
    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        final HolderGetter<StructureProcessorList> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends StructureProcessorList>>)Registries.PROCESSOR_LIST);
        final Holder<StructureProcessorList> orThrow = holderGetter.getOrThrow(ProcessorLists.ANCIENT_CITY_START_DEGRADATION);
        final HolderGetter<StructureTemplatePool> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow2 = holderGetter2.getOrThrow(Pools.EMPTY);
        context.register(AncientCityStructurePieces.START, new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_1", orThrow), 1), Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_2", orThrow), 1), Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_3", orThrow), 1)), StructureTemplatePool.Projection.RIGID));
        AncientCityStructurePools.bootstrap(context);
    }
    
    static {
        START = Pools.createKey("ancient_city/city_center");
    }
}
