// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.chicken;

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

public class ChickenVariants
{
    public static final ResourceKey<ChickenVariant> TEMPERATE;
    public static final ResourceKey<ChickenVariant> WARM;
    public static final ResourceKey<ChickenVariant> COLD;
    public static final ResourceKey<ChickenVariant> DEFAULT;
    
    private static ResourceKey<ChickenVariant> createKey(final Identifier name) {
        return ResourceKey.create((ResourceKey<? extends Registry<ChickenVariant>>)Registries.CHICKEN_VARIANT, name);
    }
    
    public static void bootstrap(final BootstrapContext<ChickenVariant> context) {
        register(context, ChickenVariants.TEMPERATE, ChickenVariant.ModelType.NORMAL, "temperate_chicken", SpawnPrioritySelectors.fallback(0));
        register(context, ChickenVariants.WARM, ChickenVariant.ModelType.NORMAL, "warm_chicken", BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS);
        register(context, ChickenVariants.COLD, ChickenVariant.ModelType.COLD, "cold_chicken", BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS);
    }
    
    private static void register(final BootstrapContext<ChickenVariant> context, final ResourceKey<ChickenVariant> key, final ChickenVariant.ModelType modelType, final String name, final TagKey<Biome> biomes) {
        final HolderSet<Biome> orThrow = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(biomes);
        register(context, key, modelType, name, SpawnPrioritySelectors.single(new BiomeCheck(orThrow), 1));
    }
    
    private static void register(final BootstrapContext<ChickenVariant> context, final ResourceKey<ChickenVariant> key, final ChickenVariant.ModelType modelType, final String name, final SpawnPrioritySelectors spawnConditions) {
        final Identifier identifier = Identifier.withDefaultNamespace("entity/chicken/" + name);
        context.register(key, new ChickenVariant(new ModelAndTexture<ChickenVariant.ModelType>(modelType, identifier), spawnConditions));
    }
    
    static {
        TEMPERATE = createKey(TemperatureVariants.TEMPERATE);
        WARM = createKey(TemperatureVariants.WARM);
        COLD = createKey(TemperatureVariants.COLD);
        DEFAULT = ChickenVariants.TEMPERATE;
    }
}
