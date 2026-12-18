// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.PileFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class VillagePlacements
{
    public static final ResourceKey<PlacedFeature> PILE_HAY_VILLAGE;
    public static final ResourceKey<PlacedFeature> PILE_MELON_VILLAGE;
    public static final ResourceKey<PlacedFeature> PILE_SNOW_VILLAGE;
    public static final ResourceKey<PlacedFeature> PILE_ICE_VILLAGE;
    public static final ResourceKey<PlacedFeature> PILE_PUMPKIN_VILLAGE;
    public static final ResourceKey<PlacedFeature> OAK_VILLAGE;
    public static final ResourceKey<PlacedFeature> ACACIA_VILLAGE;
    public static final ResourceKey<PlacedFeature> SPRUCE_VILLAGE;
    public static final ResourceKey<PlacedFeature> PINE_VILLAGE;
    public static final ResourceKey<PlacedFeature> PATCH_CACTUS_VILLAGE;
    public static final ResourceKey<PlacedFeature> FLOWER_PLAIN_VILLAGE;
    public static final ResourceKey<PlacedFeature> PATCH_TAIGA_GRASS_VILLAGE;
    public static final ResourceKey<PlacedFeature> PATCH_BERRY_BUSH_VILLAGE;
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(PileFeatures.PILE_HAY);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(PileFeatures.PILE_MELON);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(PileFeatures.PILE_SNOW);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(PileFeatures.PILE_ICE);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(PileFeatures.PILE_PUMPKIN);
        final Holder<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(TreeFeatures.OAK);
        final Holder<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(TreeFeatures.ACACIA);
        final Holder<ConfiguredFeature<?, ?>> orThrow8 = holderGetter.getOrThrow(TreeFeatures.SPRUCE);
        final Holder<ConfiguredFeature<?, ?>> orThrow9 = holderGetter.getOrThrow(TreeFeatures.PINE);
        final Holder<ConfiguredFeature<?, ?>> orThrow10 = holderGetter.getOrThrow(VegetationFeatures.PATCH_CACTUS);
        final Holder<ConfiguredFeature<?, ?>> orThrow11 = holderGetter.getOrThrow(VegetationFeatures.FLOWER_PLAIN);
        final Holder<ConfiguredFeature<?, ?>> orThrow12 = holderGetter.getOrThrow(VegetationFeatures.PATCH_TAIGA_GRASS);
        final Holder<ConfiguredFeature<?, ?>> orThrow13 = holderGetter.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH);
        PlacementUtils.register(context, VillagePlacements.PILE_HAY_VILLAGE, orThrow, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PILE_MELON_VILLAGE, orThrow2, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PILE_SNOW_VILLAGE, orThrow3, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PILE_ICE_VILLAGE, orThrow4, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PILE_PUMPKIN_VILLAGE, orThrow5, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.OAK_VILLAGE, orThrow6, PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING));
        PlacementUtils.register(context, VillagePlacements.ACACIA_VILLAGE, orThrow7, PlacementUtils.filteredByBlockSurvival(Blocks.ACACIA_SAPLING));
        PlacementUtils.register(context, VillagePlacements.SPRUCE_VILLAGE, orThrow8, PlacementUtils.filteredByBlockSurvival(Blocks.SPRUCE_SAPLING));
        PlacementUtils.register(context, VillagePlacements.PINE_VILLAGE, orThrow9, PlacementUtils.filteredByBlockSurvival(Blocks.SPRUCE_SAPLING));
        PlacementUtils.register(context, VillagePlacements.PATCH_CACTUS_VILLAGE, orThrow10, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.FLOWER_PLAIN_VILLAGE, orThrow11, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PATCH_TAIGA_GRASS_VILLAGE, orThrow12, new PlacementModifier[0]);
        PlacementUtils.register(context, VillagePlacements.PATCH_BERRY_BUSH_VILLAGE, orThrow13, new PlacementModifier[0]);
    }
    
    static {
        PILE_HAY_VILLAGE = PlacementUtils.createKey("pile_hay");
        PILE_MELON_VILLAGE = PlacementUtils.createKey("pile_melon");
        PILE_SNOW_VILLAGE = PlacementUtils.createKey("pile_snow");
        PILE_ICE_VILLAGE = PlacementUtils.createKey("pile_ice");
        PILE_PUMPKIN_VILLAGE = PlacementUtils.createKey("pile_pumpkin");
        OAK_VILLAGE = PlacementUtils.createKey("oak");
        ACACIA_VILLAGE = PlacementUtils.createKey("acacia");
        SPRUCE_VILLAGE = PlacementUtils.createKey("spruce");
        PINE_VILLAGE = PlacementUtils.createKey("pine");
        PATCH_CACTUS_VILLAGE = PlacementUtils.createKey("patch_cactus");
        FLOWER_PLAIN_VILLAGE = PlacementUtils.createKey("flower_plain");
        PATCH_TAIGA_GRASS_VILLAGE = PlacementUtils.createKey("patch_taiga_grass");
        PATCH_BERRY_BUSH_VILLAGE = PlacementUtils.createKey("patch_berry_bush");
    }
}
