// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.cow;

import net.minecraft.world.entity.animal.TemperatureVariants;
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.BiomeCheck;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class CowVariants
{
    public static final ResourceKey<CowVariant> TEMPERATE;
    public static final ResourceKey<CowVariant> WARM;
    public static final ResourceKey<CowVariant> COLD;
    public static final ResourceKey<CowVariant> DEFAULT;
    
    private static ResourceKey<CowVariant> createKey(final Identifier name) {
        return ResourceKey.create((ResourceKey<? extends Registry<CowVariant>>)Registries.COW_VARIANT, name);
    }
    
    public static void bootstrap(final BootstrapContext<CowVariant> context) {
        register(context, CowVariants.TEMPERATE, CowVariant.ModelType.NORMAL, "temperate_cow", SpawnPrioritySelectors.fallback(0));
        register(context, CowVariants.WARM, CowVariant.ModelType.WARM, "warm_cow", BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS);
        register(context, CowVariants.COLD, CowVariant.ModelType.COLD, "cold_cow", BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS);
    }
    
    private static void register(final BootstrapContext<CowVariant> context, final ResourceKey<CowVariant> key, final CowVariant.ModelType modelType, final String assetId, final TagKey<Biome> biomes) {
        final HolderSet<Biome> orThrow = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(biomes);
        register(context, key, modelType, assetId, SpawnPrioritySelectors.single(new BiomeCheck(orThrow), 1));
    }
    
    private static void register(final BootstrapContext<CowVariant> context, final ResourceKey<CowVariant> key, final CowVariant.ModelType modelType, final String assetId, final SpawnPrioritySelectors spawnConditions) {
        final Identifier identifier = Identifier.withDefaultNamespace("entity/cow/" + assetId);
        context.register(key, new CowVariant(new ModelAndTexture<CowVariant.ModelType>(modelType, identifier), spawnConditions));
    }
    
    static {
        TEMPERATE = createKey(TemperatureVariants.TEMPERATE);
        WARM = createKey(TemperatureVariants.WARM);
        COLD = createKey(TemperatureVariants.COLD);
        DEFAULT = CowVariants.TEMPERATE;
    }
}
