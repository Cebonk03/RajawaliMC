// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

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

public class ZombieNautilusVariants
{
    public static final ResourceKey<ZombieNautilusVariant> TEMPERATE;
    public static final ResourceKey<ZombieNautilusVariant> WARM;
    public static final ResourceKey<ZombieNautilusVariant> DEFAULT;
    
    private static ResourceKey<ZombieNautilusVariant> createKey(final Identifier id) {
        return ResourceKey.create((ResourceKey<? extends Registry<ZombieNautilusVariant>>)Registries.ZOMBIE_NAUTILUS_VARIANT, id);
    }
    
    public static void bootstrap(final BootstrapContext<ZombieNautilusVariant> context) {
        register(context, ZombieNautilusVariants.TEMPERATE, ZombieNautilusVariant.ModelType.NORMAL, "zombie_nautilus", SpawnPrioritySelectors.fallback(0));
        register(context, ZombieNautilusVariants.WARM, ZombieNautilusVariant.ModelType.WARM, "zombie_nautilus_coral", BiomeTags.SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS);
    }
    
    private static void register(final BootstrapContext<ZombieNautilusVariant> context, final ResourceKey<ZombieNautilusVariant> key, final ZombieNautilusVariant.ModelType modelType, final String textureName, final TagKey<Biome> spawnBiome) {
        final HolderSet<Biome> orThrow = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(spawnBiome);
        register(context, key, modelType, textureName, SpawnPrioritySelectors.single(new BiomeCheck(orThrow), 1));
    }
    
    private static void register(final BootstrapContext<ZombieNautilusVariant> context, final ResourceKey<ZombieNautilusVariant> key, final ZombieNautilusVariant.ModelType modelType, final String textureName, final SpawnPrioritySelectors selectors) {
        final Identifier identifier = Identifier.withDefaultNamespace("entity/nautilus/" + textureName);
        context.register(key, new ZombieNautilusVariant(new ModelAndTexture<ZombieNautilusVariant.ModelType>(modelType, identifier), selectors));
    }
    
    static {
        TEMPERATE = createKey(TemperatureVariants.TEMPERATE);
        WARM = createKey(TemperatureVariants.WARM);
        DEFAULT = ZombieNautilusVariants.TEMPERATE;
    }
}
