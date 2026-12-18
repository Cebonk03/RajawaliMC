// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.flat;

import net.minecraft.world.item.Items;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.core.Holder;
import java.util.List;
import net.minecraft.core.HolderGetter;
import java.util.Objects;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import java.util.Set;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class FlatLevelGeneratorPresets
{
    public static final ResourceKey<FlatLevelGeneratorPreset> CLASSIC_FLAT;
    public static final ResourceKey<FlatLevelGeneratorPreset> TUNNELERS_DREAM;
    public static final ResourceKey<FlatLevelGeneratorPreset> WATER_WORLD;
    public static final ResourceKey<FlatLevelGeneratorPreset> OVERWORLD;
    public static final ResourceKey<FlatLevelGeneratorPreset> SNOWY_KINGDOM;
    public static final ResourceKey<FlatLevelGeneratorPreset> BOTTOMLESS_PIT;
    public static final ResourceKey<FlatLevelGeneratorPreset> DESERT;
    public static final ResourceKey<FlatLevelGeneratorPreset> REDSTONE_READY;
    public static final ResourceKey<FlatLevelGeneratorPreset> THE_VOID;
    
    public static void bootstrap(final BootstrapContext<FlatLevelGeneratorPreset> context) {
        new Bootstrap(context).run();
    }
    
    private static ResourceKey<FlatLevelGeneratorPreset> register(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<FlatLevelGeneratorPreset>>)Registries.FLAT_LEVEL_GENERATOR_PRESET, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLASSIC_FLAT = register("classic_flat");
        TUNNELERS_DREAM = register("tunnelers_dream");
        WATER_WORLD = register("water_world");
        OVERWORLD = register("overworld");
        SNOWY_KINGDOM = register("snowy_kingdom");
        BOTTOMLESS_PIT = register("bottomless_pit");
        DESERT = register("desert");
        REDSTONE_READY = register("redstone_ready");
        THE_VOID = register("the_void");
    }
    
    static class Bootstrap
    {
        private final BootstrapContext<FlatLevelGeneratorPreset> context;
        
        Bootstrap(final BootstrapContext<FlatLevelGeneratorPreset> context) {
            this.context = context;
        }
        
        private void register(final ResourceKey<FlatLevelGeneratorPreset> presetKey, final ItemLike displayItem, final ResourceKey<Biome> biomeKey, final Set<ResourceKey<StructureSet>> structureSetKeys, final boolean setDecoration, final boolean addLakes, final FlatLayerInfo... flatLayerInfos) {
            final HolderGetter<StructureSet> holderGetter = this.context.lookup((ResourceKey<? extends Registry<? extends StructureSet>>)Registries.STRUCTURE_SET);
            final HolderGetter<PlacedFeature> holderGetter2 = this.context.lookup((ResourceKey<? extends Registry<? extends PlacedFeature>>)Registries.PLACED_FEATURE);
            final HolderGetter<Biome> holderGetter3 = this.context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME);
            final Stream<Object> stream = structureSetKeys.stream();
            final HolderGetter<StructureSet> obj = holderGetter;
            Objects.requireNonNull(obj);
            final HolderSet.Direct<StructureSet> direct = (HolderSet.Direct<StructureSet>)HolderSet.direct((List<? extends Holder<Object>>)stream.map((Function<? super Object, ?>)obj::getOrThrow).collect((Collector<? super Object, ?, List<? extends Holder<T>>>)Collectors.toList()));
            final FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings((Optional<HolderSet<StructureSet>>)Optional.of(direct), holderGetter3.getOrThrow(biomeKey), FlatLevelGeneratorSettings.createLakesList(holderGetter2));
            if (setDecoration) {
                flatLevelGeneratorSettings.setDecoration();
            }
            if (addLakes) {
                flatLevelGeneratorSettings.setAddLakes();
            }
            for (int i = flatLayerInfos.length - 1; i >= 0; --i) {
                flatLevelGeneratorSettings.getLayersInfo().add(flatLayerInfos[i]);
            }
            this.context.register(presetKey, new FlatLevelGeneratorPreset(displayItem.asItem().builtInRegistryHolder(), flatLevelGeneratorSettings));
        }
        
        public void run() {
            this.register(FlatLevelGeneratorPresets.CLASSIC_FLAT, Blocks.GRASS_BLOCK, Biomes.PLAINS, ImmutableSet.of(BuiltinStructureSets.VILLAGES), false, false, new FlatLayerInfo(1, Blocks.GRASS_BLOCK), new FlatLayerInfo(2, Blocks.DIRT), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.TUNNELERS_DREAM, Blocks.STONE, Biomes.WINDSWEPT_HILLS, ImmutableSet.of(BuiltinStructureSets.MINESHAFTS, BuiltinStructureSets.STRONGHOLDS), true, false, new FlatLayerInfo(1, Blocks.GRASS_BLOCK), new FlatLayerInfo(5, Blocks.DIRT), new FlatLayerInfo(230, Blocks.STONE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.WATER_WORLD, Items.WATER_BUCKET, Biomes.DEEP_OCEAN, ImmutableSet.of(BuiltinStructureSets.OCEAN_RUINS, BuiltinStructureSets.SHIPWRECKS, BuiltinStructureSets.OCEAN_MONUMENTS), false, false, new FlatLayerInfo(90, Blocks.WATER), new FlatLayerInfo(5, Blocks.GRAVEL), new FlatLayerInfo(5, Blocks.DIRT), new FlatLayerInfo(5, Blocks.STONE), new FlatLayerInfo(64, Blocks.DEEPSLATE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.OVERWORLD, Blocks.SHORT_GRASS, Biomes.PLAINS, ImmutableSet.of(BuiltinStructureSets.VILLAGES, BuiltinStructureSets.MINESHAFTS, BuiltinStructureSets.PILLAGER_OUTPOSTS, BuiltinStructureSets.RUINED_PORTALS, BuiltinStructureSets.STRONGHOLDS), true, true, new FlatLayerInfo(1, Blocks.GRASS_BLOCK), new FlatLayerInfo(3, Blocks.DIRT), new FlatLayerInfo(59, Blocks.STONE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.SNOWY_KINGDOM, Blocks.SNOW, Biomes.SNOWY_PLAINS, ImmutableSet.of(BuiltinStructureSets.VILLAGES, BuiltinStructureSets.IGLOOS), false, false, new FlatLayerInfo(1, Blocks.SNOW), new FlatLayerInfo(1, Blocks.GRASS_BLOCK), new FlatLayerInfo(3, Blocks.DIRT), new FlatLayerInfo(59, Blocks.STONE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.BOTTOMLESS_PIT, Items.FEATHER, Biomes.PLAINS, ImmutableSet.of(BuiltinStructureSets.VILLAGES), false, false, new FlatLayerInfo(1, Blocks.GRASS_BLOCK), new FlatLayerInfo(3, Blocks.DIRT), new FlatLayerInfo(2, Blocks.COBBLESTONE));
            this.register(FlatLevelGeneratorPresets.DESERT, Blocks.SAND, Biomes.DESERT, ImmutableSet.of(BuiltinStructureSets.VILLAGES, BuiltinStructureSets.DESERT_PYRAMIDS, BuiltinStructureSets.MINESHAFTS, BuiltinStructureSets.STRONGHOLDS), true, false, new FlatLayerInfo(8, Blocks.SAND), new FlatLayerInfo(52, Blocks.SANDSTONE), new FlatLayerInfo(3, Blocks.STONE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.REDSTONE_READY, Items.REDSTONE, Biomes.DESERT, (Set<ResourceKey<StructureSet>>)ImmutableSet.of(), false, false, new FlatLayerInfo(116, Blocks.SANDSTONE), new FlatLayerInfo(3, Blocks.STONE), new FlatLayerInfo(1, Blocks.BEDROCK));
            this.register(FlatLevelGeneratorPresets.THE_VOID, Blocks.BARRIER, Biomes.THE_VOID, (Set<ResourceKey<StructureSet>>)ImmutableSet.of(), true, false, new FlatLayerInfo(1, Blocks.AIR));
        }
    }
}
