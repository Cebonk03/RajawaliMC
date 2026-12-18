// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.registries;

import net.minecraft.world.level.biome.Biome;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.core.Cloner;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;

public class RegistryPatchGenerator
{
    public static CompletableFuture<RegistrySetBuilder.PatchedRegistries> createLookup(final CompletableFuture<HolderLookup.Provider> lookup, final RegistrySetBuilder registrySetBuilder) {
        return lookup.thenApply(provider -> {
            final RegistryAccess.Frozen frozen = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            final Cloner.Factory factory = new Cloner.Factory();
            RegistryDataLoader.WORLDGEN_REGISTRIES.forEach(registryData -> {
                Objects.requireNonNull(factory);
                registryData.runWithArguments(factory::addCodec);
                return;
            });
            final RegistrySetBuilder.PatchedRegistries patchedRegistries = registrySetBuilder.buildPatch(frozen, provider, factory);
            final HolderLookup.Provider provider2 = patchedRegistries.full();
            final Optional<? extends HolderLookup.RegistryLookup<Biome>> optional = (Optional<? extends HolderLookup.RegistryLookup<Biome>>)provider2.lookup((ResourceKey<? extends Registry<?>>)Registries.BIOME);
            final Optional<? extends HolderLookup.RegistryLookup<PlacedFeature>> optional2 = (Optional<? extends HolderLookup.RegistryLookup<PlacedFeature>>)provider2.lookup((ResourceKey<? extends Registry<?>>)Registries.PLACED_FEATURE);
            if (optional.isPresent() || optional2.isPresent()) {
                VanillaRegistries.validateThatAllBiomeFeaturesHaveBiomeFilter(DataFixUtils.orElseGet((Optional<? extends HolderGetter<PlacedFeature>>)optional2, () -> provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.PLACED_FEATURE)), DataFixUtils.orElseGet((Optional<? extends HolderLookup<Biome>>)optional, () -> provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME)));
            }
            return patchedRegistries;
        });
    }
}
