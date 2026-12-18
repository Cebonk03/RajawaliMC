// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;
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

public class PillagerOutpostPools
{
    public static final ResourceKey<StructureTemplatePool> START;
    
    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        final HolderGetter<StructureProcessorList> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends StructureProcessorList>>)Registries.PROCESSOR_LIST);
        final Holder<StructureProcessorList> orThrow = holderGetter.getOrThrow(ProcessorLists.OUTPOST_ROT);
        final HolderGetter<StructureTemplatePool> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow2 = holderGetter2.getOrThrow(Pools.EMPTY);
        context.register(PillagerOutpostPools.START, new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.legacy("pillager_outpost/base_plate"), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "pillager_outpost/towers", new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.list((List<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>>)ImmutableList.of(StructurePoolElement.legacy("pillager_outpost/watchtower"), StructurePoolElement.legacy("pillager_outpost/watchtower_overgrown", orThrow))), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "pillager_outpost/feature_plates", new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_plate"), 1)), StructureTemplatePool.Projection.TERRAIN_MATCHING));
        Pools.register(context, "pillager_outpost/features", new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_cage1"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_cage2"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_cage_with_allays"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_logs"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_tent1"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_tent2"), 1), Pair.of(StructurePoolElement.legacy("pillager_outpost/feature_targets"), 1), (Pair<Function<StructureTemplatePool.Projection, LegacySinglePoolElement>, Integer>)Pair.of(StructurePoolElement.empty(), 6)), StructureTemplatePool.Projection.RIGID));
    }
    
    static {
        START = Pools.createKey("pillager_outpost/base_plates");
    }
}
