// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.flat;

import java.util.function.Function;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.resources.RegistryOps;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import java.util.Iterator;
import com.google.common.collect.Lists;
import java.util.Collection;
import com.mojang.serialization.DataResult;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class FlatLevelGeneratorSettings
{
    private static final Logger LOGGER;
    public static final Codec<FlatLevelGeneratorSettings> CODEC;
    private final Optional<HolderSet<StructureSet>> structureOverrides;
    private final List<FlatLayerInfo> layersInfo;
    private final Holder<Biome> biome;
    private final List<BlockState> layers;
    private boolean voidGen;
    private boolean decoration;
    private boolean addLakes;
    private final List<Holder<PlacedFeature>> lakes;
    
    private static DataResult<FlatLevelGeneratorSettings> validateHeight(final FlatLevelGeneratorSettings flatSettings) {
        final int i = flatSettings.layersInfo.stream().mapToInt(FlatLayerInfo::getHeight).sum();
        return (i > 4064) ? DataResult.error(() -> "Sum of layer heights is > 4064", flatSettings) : DataResult.success(flatSettings);
    }
    
    private FlatLevelGeneratorSettings(final Optional<HolderSet<StructureSet>> structureOverrides, final List<FlatLayerInfo> layersInfo, final boolean addLakes, final boolean decoration, final Optional<Holder<Biome>> biome, final Holder.Reference<Biome> defaultBiome, final Holder<PlacedFeature> lavaUnderground, final Holder<PlacedFeature> lavaSurface) {
        this(structureOverrides, getBiome(biome, defaultBiome), List.of(lavaUnderground, lavaSurface));
        if (addLakes) {
            this.setAddLakes();
        }
        if (decoration) {
            this.setDecoration();
        }
        this.layersInfo.addAll(layersInfo);
        this.updateLayers();
    }
    
    private static Holder<Biome> getBiome(final Optional<? extends Holder<Biome>> biome, final Holder<Biome> defaultBiome) {
        if (biome.isEmpty()) {
            FlatLevelGeneratorSettings.LOGGER.error("Unknown biome, defaulting to plains");
            return defaultBiome;
        }
        return (Holder)biome.get();
    }
    
    public FlatLevelGeneratorSettings(final Optional<HolderSet<StructureSet>> structureOverrides, final Holder<Biome> biome, final List<Holder<PlacedFeature>> lakes) {
        this.layersInfo = (List<FlatLayerInfo>)Lists.newArrayList();
        this.structureOverrides = structureOverrides;
        this.biome = biome;
        this.layers = (List<BlockState>)Lists.newArrayList();
        this.lakes = lakes;
    }
    
    public FlatLevelGeneratorSettings withBiomeAndLayers(final List<FlatLayerInfo> layerInfos, final Optional<HolderSet<StructureSet>> structureSets, final Holder<Biome> biome) {
        final FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureSets, biome, this.lakes);
        for (final FlatLayerInfo flatLayerInfo : layerInfos) {
            flatLevelGeneratorSettings.layersInfo.add(new FlatLayerInfo(flatLayerInfo.getHeight(), flatLayerInfo.getBlockState().getBlock()));
            flatLevelGeneratorSettings.updateLayers();
        }
        if (this.decoration) {
            flatLevelGeneratorSettings.setDecoration();
        }
        if (this.addLakes) {
            flatLevelGeneratorSettings.setAddLakes();
        }
        return flatLevelGeneratorSettings;
    }
    
    public void setDecoration() {
        this.decoration = true;
    }
    
    public void setAddLakes() {
        this.addLakes = true;
    }
    
    public BiomeGenerationSettings adjustGenerationSettings(final Holder<Biome> biome) {
        if (!biome.equals(this.biome)) {
            return biome.value().getGenerationSettings();
        }
        final BiomeGenerationSettings generationSettings = this.getBiome().value().getGenerationSettings();
        final BiomeGenerationSettings.PlainBuilder plainBuilder = new BiomeGenerationSettings.PlainBuilder();
        if (this.addLakes) {
            for (final Holder<PlacedFeature> holder : this.lakes) {
                plainBuilder.addFeature(GenerationStep.Decoration.LAKES, holder);
            }
        }
        final boolean flag = (!this.voidGen || biome.is(Biomes.THE_VOID)) && this.decoration;
        if (flag) {
            final List<HolderSet<PlacedFeature>> list = generationSettings.features();
            for (int i = 0; i < list.size(); ++i) {
                if (i != GenerationStep.Decoration.UNDERGROUND_STRUCTURES.ordinal() && i != GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal() && (!this.addLakes || i != GenerationStep.Decoration.LAKES.ordinal())) {
                    for (final Holder<PlacedFeature> holder2 : list.get(i)) {
                        plainBuilder.addFeature(i, holder2);
                    }
                }
            }
        }
        final List<BlockState> list2 = this.getLayers();
        for (int ix = 0; ix < list2.size(); ++ix) {
            final BlockState blockState = list2.get(ix);
            if (!Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                list2.set(ix, null);
                plainBuilder.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PlacementUtils.inlinePlaced(Feature.FILL_LAYER, new LayerConfiguration(ix, blockState), new PlacementModifier[0]));
            }
        }
        return plainBuilder.build();
    }
    
    public Optional<HolderSet<StructureSet>> structureOverrides() {
        return this.structureOverrides;
    }
    
    public Holder<Biome> getBiome() {
        return this.biome;
    }
    
    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }
    
    public List<BlockState> getLayers() {
        return this.layers;
    }
    
    public void updateLayers() {
        this.layers.clear();
        for (final FlatLayerInfo flatLayerInfo : this.layersInfo) {
            for (int i = 0; i < flatLayerInfo.getHeight(); ++i) {
                this.layers.add(flatLayerInfo.getBlockState());
            }
        }
        this.voidGen = this.layers.stream().allMatch(blockState -> blockState.is(Blocks.AIR));
    }
    
    public static FlatLevelGeneratorSettings getDefault(final HolderGetter<Biome> biomes, final HolderGetter<StructureSet> structureSetGetter, final HolderGetter<PlacedFeature> placedFeatureGetter) {
        final HolderSet<StructureSet> holderSet = (HolderSet<StructureSet>)HolderSet.direct(structureSetGetter.getOrThrow(BuiltinStructureSets.STRONGHOLDS), structureSetGetter.getOrThrow(BuiltinStructureSets.VILLAGES));
        final FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(Optional.of(holderSet), getDefaultBiome(biomes), createLakesList(placedFeatureGetter));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flatLevelGeneratorSettings.updateLayers();
        return flatLevelGeneratorSettings;
    }
    
    public static Holder<Biome> getDefaultBiome(final HolderGetter<Biome> biomes) {
        return biomes.getOrThrow(Biomes.PLAINS);
    }
    
    public static List<Holder<PlacedFeature>> createLakesList(final HolderGetter<PlacedFeature> placedFeatureGetter) {
        return (List<Holder<PlacedFeature>>)List.of(placedFeatureGetter.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND), placedFeatureGetter.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_SURFACE));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE_SET).lenientOptionalFieldOf("structure_overrides").forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.structureOverrides), FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter(FlatLevelGeneratorSettings::getLayersInfo), Codec.BOOL.fieldOf("lakes").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.addLakes), Codec.BOOL.fieldOf("features").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.decoration), Biome.CODEC.lenientOptionalFieldOf("biome").orElseGet(Optional::empty).forGetter(flatLevelGeneratorSettings -> Optional.of(flatLevelGeneratorSettings.biome)), RegistryOps.retrieveElement(Biomes.PLAINS), RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND), RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_SURFACE)).apply(instance, FlatLevelGeneratorSettings::new)).comapFlatMap((Function<? super Object, ? extends DataResult<? extends FlatLevelGeneratorSettings>>)FlatLevelGeneratorSettings::validateHeight, (Function<? super FlatLevelGeneratorSettings, ?>)Function.identity()).stable();
    }
}
