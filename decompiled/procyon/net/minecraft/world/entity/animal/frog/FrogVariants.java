// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import net.minecraft.world.entity.animal.TemperatureVariants;
import net.minecraft.core.ClientAsset;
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

public interface FrogVariants
{
    public static final ResourceKey<FrogVariant> TEMPERATE = createKey(TemperatureVariants.TEMPERATE);
    public static final ResourceKey<FrogVariant> WARM = createKey(TemperatureVariants.WARM);
    public static final ResourceKey<FrogVariant> COLD = createKey(TemperatureVariants.COLD);
    
    default ResourceKey<FrogVariant> createKey(final Identifier name) {
        return ResourceKey.create((ResourceKey<? extends Registry<FrogVariant>>)Registries.FROG_VARIANT, name);
    }
    
    default void bootstrap(final BootstrapContext<FrogVariant> context) {
        register(context, FrogVariants.TEMPERATE, "entity/frog/temperate_frog", SpawnPrioritySelectors.fallback(0));
        register(context, FrogVariants.WARM, "entity/frog/warm_frog", BiomeTags.SPAWNS_WARM_VARIANT_FROGS);
        register(context, FrogVariants.COLD, "entity/frog/cold_frog", BiomeTags.SPAWNS_COLD_VARIANT_FROGS);
    }
    
    default void register(final BootstrapContext<FrogVariant> context, final ResourceKey<FrogVariant> key, final String name, final TagKey<Biome> biome) {
        final HolderSet<Biome> orThrow = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(biome);
        register(context, key, name, SpawnPrioritySelectors.single(new BiomeCheck(orThrow), 1));
    }
    
    default void register(final BootstrapContext<FrogVariant> context, final ResourceKey<FrogVariant> key, final String name, final SpawnPrioritySelectors spawnConditions) {
        context.register(key, new FrogVariant(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace(name)), spawnConditions));
    }
}
