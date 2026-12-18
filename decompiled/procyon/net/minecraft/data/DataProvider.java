// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.util.Util;
import java.io.IOException;
import net.minecraft.util.GsonHelper;
import java.io.Writer;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import com.google.gson.stream.JsonWriter;
import java.io.OutputStream;
import com.google.common.hash.HashingOutputStream;
import com.google.common.hash.Hashing;
import java.io.ByteArrayOutputStream;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.HolderLookup;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import java.util.Map;
import com.mojang.serialization.Codec;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import java.util.Comparator;
import java.util.function.ToIntFunction;

public interface DataProvider
{
    public static final ToIntFunction<String> FIXED_ORDER_FIELDS = Util.make(new Object2IntOpenHashMap(), map -> {
        map.put("type", 0);
        map.put("parent", 1);
        map.defaultReturnValue(2);
        return;
    });
    public static final Comparator<String> KEY_COMPARATOR = Comparator.comparingInt((ToIntFunction<? super String>)DataProvider.FIXED_ORDER_FIELDS).thenComparing(string -> string);
    public static final Logger LOGGER = LogUtils.getLogger();
    
    CompletableFuture<?> run(final CachedOutput p0);
    
    String getName();
    
    default <T> CompletableFuture<?> saveAll(final CachedOutput output, final Codec<T> codec, final PackOutput.PathProvider pathProvider, final Map<Identifier, T> entries) {
        Objects.requireNonNull(pathProvider);
        return saveAll(output, codec, pathProvider::json, entries);
    }
    
    default <T, E> CompletableFuture<?> saveAll(final CachedOutput output, final Codec<E> codec, final Function<T, Path> pathGetter, final Map<T, E> entries) {
        return saveAll(output, object -> codec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(), pathGetter, entries);
    }
    
    default <T, E> CompletableFuture<?> saveAll(final CachedOutput output, final Function<E, JsonElement> serializer, final Function<T, Path> pathGetter, final Map<T, E> entries) {
        return CompletableFuture.allOf((CompletableFuture<?>[])entries.entrySet().stream().map(entry -> {
            final Path path = pathGetter.apply(entry.getKey());
            final JsonElement jsonElement = serializer.apply(entry.getValue());
            return saveStable(output, jsonElement, path);
        }).toArray(CompletableFuture[]::new));
    }
    
    default <T> CompletableFuture<?> saveStable(final CachedOutput output, final HolderLookup.Provider registries, final Codec<T> codec, final T value, final Path path) {
        final RegistryOps<JsonElement> registryOps = registries.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        return saveStable(output, registryOps, codec, value, path);
    }
    
    default <T> CompletableFuture<?> saveStable(final CachedOutput output, final Codec<T> codec, final T value, final Path path) {
        return saveStable(output, JsonOps.INSTANCE, codec, value, path);
    }
    
    default <T> CompletableFuture<?> saveStable(final CachedOutput output, final DynamicOps<JsonElement> ops, final Codec<T> codec, final T value, final Path path) {
        final JsonElement jsonElement = codec.encodeStart(ops, value).getOrThrow();
        return saveStable(output, jsonElement, path);
    }
    
    default CompletableFuture<?> saveStable(final CachedOutput output, final JsonElement json, final Path path) {
        return CompletableFuture.runAsync(() -> {
            try {
                final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                final HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), (OutputStream)byteArrayOutputStream);
                new JsonWriter(new OutputStreamWriter((OutputStream)hashingOutputStream, StandardCharsets.UTF_8));
                final JsonWriter jsonWriter2;
                try (final JsonWriter jsonWriter = jsonWriter2) {
                    jsonWriter.setSerializeNulls(false);
                    jsonWriter.setIndent("  ");
                    GsonHelper.writeValue(jsonWriter, json, DataProvider.KEY_COMPARATOR);
                }
                output.writeIfNeeded(path, byteArrayOutputStream.toByteArray(), hashingOutputStream.hash());
            }
            catch (final IOException var10) {
                DataProvider.LOGGER.error("Failed to save file to {}", path, var10);
            }
        }, Util.backgroundExecutor().forName("saveStable"));
    }
    
    @FunctionalInterface
    public interface Factory<T extends DataProvider>
    {
        T create(final PackOutput p0);
    }
}
