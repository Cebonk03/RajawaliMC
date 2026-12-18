// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.core.DefaultedRegistry;
import java.nio.file.Path;
import com.google.gson.JsonElement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class RegistryDumpReport implements DataProvider
{
    private final PackOutput output;
    
    public RegistryDumpReport(final PackOutput output) {
        this.output = output;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final JsonObject jsonObject = new JsonObject();
        BuiltInRegistries.REGISTRY.listElements().forEach(holder -> jsonObject.add(holder.key().identifier().toString(), dumpRegistry(holder.value())));
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("registries.json");
        return DataProvider.saveStable(output, jsonObject, path);
    }
    
    private static <T> JsonElement dumpRegistry(final Registry<T> registry) {
        final JsonObject jsonObject = new JsonObject();
        if (registry instanceof final DefaultedRegistry defaultedRegistry) {
            final Identifier defaultKey = defaultedRegistry.getDefaultKey();
            jsonObject.addProperty("default", defaultKey.toString());
        }
        final int id = BuiltInRegistries.REGISTRY.getId((Registry<?>)registry);
        jsonObject.addProperty("protocol_id", id);
        final JsonObject jsonObject2 = new JsonObject();
        registry.listElements().forEach(holder -> {
            final Object object = holder.value();
            final int id2 = registry.getId(object);
            final JsonObject jsonObject3 = new JsonObject();
            jsonObject3.addProperty("protocol_id", id2);
            jsonObject1.add(holder.key().identifier().toString(), jsonObject3);
            return;
        });
        jsonObject.add("entries", jsonObject2);
        return jsonObject;
    }
    
    @Override
    public final String getName() {
        return "Registry Dump";
    }
}
