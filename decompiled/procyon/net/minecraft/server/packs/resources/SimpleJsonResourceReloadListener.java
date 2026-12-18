// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.io.Reader;
import java.util.Iterator;
import com.google.gson.JsonParseException;
import java.io.IOException;
import net.minecraft.util.StrictJsonParser;
import java.util.HashMap;
import net.minecraft.util.profiling.ProfilerFiller;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import com.mojang.serialization.Codec;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import org.slf4j.Logger;
import net.minecraft.resources.Identifier;
import java.util.Map;

public abstract class SimpleJsonResourceReloadListener<T> extends SimplePreparableReloadListener<Map<Identifier, T>>
{
    private static final Logger LOGGER;
    private final DynamicOps<JsonElement> ops;
    private final Codec<T> codec;
    private final FileToIdConverter lister;
    
    protected SimpleJsonResourceReloadListener(final HolderLookup.Provider provider, final Codec<T> codec, final ResourceKey<? extends Registry<T>> registryKey) {
        this((DynamicOps)provider.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), codec, FileToIdConverter.registry(registryKey));
    }
    
    protected SimpleJsonResourceReloadListener(final Codec<T> codec, final FileToIdConverter lister) {
        this(JsonOps.INSTANCE, codec, lister);
    }
    
    private SimpleJsonResourceReloadListener(final DynamicOps<JsonElement> ops, final Codec<T> codec, final FileToIdConverter lister) {
        this.ops = ops;
        this.codec = codec;
        this.lister = lister;
    }
    
    @Override
    protected Map<Identifier, T> prepare(final ResourceManager resourceManager, final ProfilerFiller profiler) {
        final Map<Identifier, T> map = new HashMap<Identifier, T>();
        scanDirectory(resourceManager, this.lister, this.ops, this.codec, map);
        return map;
    }
    
    public static <T> void scanDirectory(final ResourceManager resourceManager, final ResourceKey<? extends Registry<T>> registryKey, final DynamicOps<JsonElement> ops, final Codec<T> codec, final Map<Identifier, T> output) {
        scanDirectory(resourceManager, FileToIdConverter.registry(registryKey), ops, codec, output);
    }
    
    public static <T> void scanDirectory(final ResourceManager resourceManager, final FileToIdConverter lister, final DynamicOps<JsonElement> ops, final Codec<T> codec, final Map<Identifier, T> output) {
        for (final Map.Entry<Identifier, Resource> entry : lister.listMatchingResources(resourceManager).entrySet()) {
            final Identifier identifier = entry.getKey();
            final Identifier identifier2 = lister.fileToId(identifier);
            try (final Reader reader = entry.getValue().openAsReader()) {
                codec.parse(ops, StrictJsonParser.parse(reader)).ifSuccess(object -> {
                    if (output.putIfAbsent(identifier1, object) != null) {
                        throw new IllegalStateException("Duplicate data file ignored with ID " + String.valueOf(identifier1));
                    }
                    else {
                        return;
                    }
                }).ifError(error -> SimpleJsonResourceReloadListener.LOGGER.error("Couldn't parse data file '{}' from '{}': {}", identifier1, identifier, error));
                if (reader == null) {
                    continue;
                }
            }
            catch (final IllegalArgumentException | IOException | JsonParseException var14) {
                SimpleJsonResourceReloadListener.LOGGER.error("Couldn't parse data file '{}' from '{}'", identifier2, identifier, var14);
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
