// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.sheep;

import net.minecraft.util.random.WeightedList;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;

public class SheepColorSpawnRules
{
    private static final SheepColorSpawnConfiguration TEMPERATE_SPAWN_CONFIGURATION;
    private static final SheepColorSpawnConfiguration WARM_SPAWN_CONFIGURATION;
    private static final SheepColorSpawnConfiguration COLD_SPAWN_CONFIGURATION;
    
    private static SheepColorProvider commonColors(final DyeColor mainColor) {
        return weighted(builder().add(single(mainColor), 499).add(single(DyeColor.PINK), 1).build());
    }
    
    public static DyeColor getSheepColor(final Holder<Biome> biome, final RandomSource random) {
        final SheepColorSpawnConfiguration sheepColorConfiguration = getSheepColorConfiguration(biome);
        return sheepColorConfiguration.colors().get(random);
    }
    
    private static SheepColorSpawnConfiguration getSheepColorConfiguration(final Holder<Biome> biome) {
        if (biome.is(BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS)) {
            return SheepColorSpawnRules.WARM_SPAWN_CONFIGURATION;
        }
        return biome.is(BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS) ? SheepColorSpawnRules.COLD_SPAWN_CONFIGURATION : SheepColorSpawnRules.TEMPERATE_SPAWN_CONFIGURATION;
    }
    
    private static SheepColorProvider weighted(final WeightedList<SheepColorProvider> colors) {
        if (colors.isEmpty()) {
            throw new IllegalArgumentException("List must be non-empty");
        }
        return random -> colors.getRandomOrThrow(random).get(random);
    }
    
    private static SheepColorProvider single(final DyeColor color) {
        return random -> color;
    }
    
    private static WeightedList.Builder<SheepColorProvider> builder() {
        return WeightedList.builder();
    }
    
    static {
        TEMPERATE_SPAWN_CONFIGURATION = new SheepColorSpawnConfiguration(weighted(builder().add(single(DyeColor.BLACK), 5).add(single(DyeColor.GRAY), 5).add(single(DyeColor.LIGHT_GRAY), 5).add(single(DyeColor.BROWN), 3).add(commonColors(DyeColor.WHITE), 82).build()));
        WARM_SPAWN_CONFIGURATION = new SheepColorSpawnConfiguration(weighted(builder().add(single(DyeColor.GRAY), 5).add(single(DyeColor.LIGHT_GRAY), 5).add(single(DyeColor.WHITE), 5).add(single(DyeColor.BLACK), 3).add(commonColors(DyeColor.BROWN), 82).build()));
        COLD_SPAWN_CONFIGURATION = new SheepColorSpawnConfiguration(weighted(builder().add(single(DyeColor.LIGHT_GRAY), 5).add(single(DyeColor.GRAY), 5).add(single(DyeColor.WHITE), 5).add(single(DyeColor.BROWN), 3).add(commonColors(DyeColor.BLACK), 82).build()));
    }
    
    record SheepColorSpawnConfiguration(SheepColorProvider colors) {}
    
    @FunctionalInterface
    interface SheepColorProvider
    {
        DyeColor get(final RandomSource p0);
    }
}
