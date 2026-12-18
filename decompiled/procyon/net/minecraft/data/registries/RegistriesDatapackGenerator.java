// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.registries;

import java.util.stream.Stream;
import java.util.concurrent.CompletionStage;
import net.minecraft.core.Holder;
import com.mojang.serialization.DataResult;
import java.nio.file.Path;
import com.mojang.serialization.Encoder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.resources.RegistryOps;
import com.google.gson.JsonElement;
import net.minecraft.resources.RegistryDataLoader;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class RegistriesDatapackGenerator implements DataProvider
{
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public RegistriesDatapackGenerator(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.registries = registries;
        this.output = output;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        return this.registries.thenCompose(provider -> {
            final RegistryOps<Object> dynamicOps = provider.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE);
            return CompletableFuture.allOf((CompletableFuture<?>[])RegistryDataLoader.WORLDGEN_REGISTRIES.stream().flatMap(registryData -> this.dumpRegistryCap(output, provider, dynamicOps, (RegistryDataLoader.RegistryData<Object>)registryData).stream()).toArray(CompletableFuture[]::new));
        });
    }
    
    private <T> Optional<CompletableFuture<?>> dumpRegistryCap(final CachedOutput output, final HolderLookup.Provider registries, final DynamicOps<JsonElement> ops, final RegistryDataLoader.RegistryData<T> registryData) {
        final ResourceKey<? extends Registry<T>> resourceKey = registryData.key();
        return registries.lookup((ResourceKey<? extends Registry<?>>)resourceKey).map(registryLookup -> {
            final PackOutput.PathProvider pathProvider = this.output.createRegistryElementsPathProvider(resourceKey);
            return CompletableFuture.allOf((CompletableFuture<?>[])registryLookup.listElements().map(reference -> dumpValue(pathProvider.json(reference.key().identifier()), output, ops, registryData.elementCodec(), reference.value())).toArray(CompletableFuture[]::new));
        });
    }
    
    private static <E> CompletableFuture<?> dumpValue(final Path valuePath, final CachedOutput output, final DynamicOps<JsonElement> ops, final Encoder<E> encoder, final E value) {
        return encoder.encodeStart(ops, value).mapOrElse(jsonElement -> DataProvider.saveStable(output, jsonElement, valuePath), error -> CompletableFuture.failedFuture(new IllegalStateException("Couldn't generate file '" + String.valueOf(valuePath) + "': " + error.message())));
    }
    
    @Override
    public final String getName() {
        return "Registries";
    }
}
