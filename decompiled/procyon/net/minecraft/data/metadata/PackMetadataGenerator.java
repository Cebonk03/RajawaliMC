// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.metadata;

import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.server.packs.PackType;
import net.minecraft.DetectedVersion;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.network.chat.Component;
import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.HashMap;
import com.google.gson.JsonElement;
import java.util.function.Supplier;
import java.util.Map;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class PackMetadataGenerator implements DataProvider
{
    private final PackOutput output;
    private final Map<String, Supplier<JsonElement>> elements;
    
    public PackMetadataGenerator(final PackOutput output) {
        this.elements = new HashMap<String, Supplier<JsonElement>>();
        this.output = output;
    }
    
    public <T> PackMetadataGenerator add(final MetadataSectionType<T> type, final T value) {
        this.elements.put(type.name(), () -> ((JsonElement)type.codec().encodeStart(JsonOps.INSTANCE, value).getOrThrow(IllegalArgumentException::new)).getAsJsonObject());
        return this;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final JsonObject jsonObject = new JsonObject();
        this.elements.forEach((name, element) -> jsonObject.add(name, element.get()));
        return DataProvider.saveStable(output, jsonObject, this.output.getOutputFolder().resolve("pack.mcmeta"));
    }
    
    @Override
    public final String getName() {
        return "Pack Metadata";
    }
    
    public static PackMetadataGenerator forFeaturePack(final PackOutput output, final Component description) {
        return new PackMetadataGenerator(output).add(PackMetadataSection.SERVER_TYPE, new PackMetadataSection(description, DetectedVersion.BUILT_IN.packVersion(PackType.SERVER_DATA).minorRange()));
    }
    
    public static PackMetadataGenerator forFeaturePack(final PackOutput output, final Component description, final FeatureFlagSet flags) {
        return forFeaturePack(output, description).add(FeatureFlagsMetadataSection.TYPE, new FeatureFlagsMetadataSection(flags));
    }
}
