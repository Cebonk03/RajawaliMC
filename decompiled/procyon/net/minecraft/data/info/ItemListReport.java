// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.core.Holder;
import java.util.concurrent.CompletionStage;
import net.minecraft.resources.RegistryOps;
import java.nio.file.Path;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class ItemListReport implements DataProvider
{
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public ItemListReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("items.json");
        return this.registries.thenCompose(provider -> {
            final JsonObject jsonObject = new JsonObject();
            final RegistryOps<JsonElement> registryOps = provider.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
            provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM).listElements().forEach(reference -> {
                final JsonObject jsonObject2 = new JsonObject();
                jsonObject2.add("components", DataComponentMap.CODEC.encodeStart((DynamicOps<JsonElement>)registryOps, reference.value().components()).getOrThrow(string -> new IllegalStateException("Failed to encode components: " + string)));
                jsonObject.add(reference.getRegisteredName(), jsonObject2);
                return;
            });
            return DataProvider.saveStable(output, jsonObject, path);
        });
    }
    
    @Override
    public final String getName() {
        return "Item List";
    }
}
