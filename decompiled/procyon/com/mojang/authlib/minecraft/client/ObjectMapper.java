// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.minecraft.client;

import com.mojang.authlib.yggdrasil.response.ProfileSearchResultsResponse;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.util.ByteBufferTypeAdapter;
import java.nio.ByteBuffer;
import com.mojang.util.InstantTypeAdapter;
import java.time.Instant;
import java.lang.reflect.Type;
import com.mojang.util.UUIDTypeAdapter;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.authlib.exceptions.MinecraftClientException;
import java.util.Objects;
import com.google.gson.Gson;

public class ObjectMapper
{
    private final Gson gson;
    
    public ObjectMapper(final Gson gson) {
        this.gson = Objects.requireNonNull(gson);
    }
    
    public <T> T readValue(final String value, final Class<T> type) {
        try {
            return this.gson.fromJson(value, type);
        }
        catch (final JsonParseException e) {
            throw new MinecraftClientException(MinecraftClientException.ErrorType.JSON_ERROR, "Failed to read value " + value, (Throwable)e);
        }
    }
    
    public String writeValueAsString(final Object entity) {
        try {
            return this.gson.toJson(entity);
        }
        catch (final RuntimeException e) {
            throw new MinecraftClientException(MinecraftClientException.ErrorType.JSON_ERROR, "Failed to write value", e);
        }
    }
    
    public static ObjectMapper create() {
        return new ObjectMapper(new GsonBuilder().registerTypeAdapter(UUID.class, new UUIDTypeAdapter()).registerTypeAdapter(Instant.class, new InstantTypeAdapter()).registerTypeHierarchyAdapter(ByteBuffer.class, new ByteBufferTypeAdapter().nullSafe()).registerTypeAdapter(PropertyMap.class, new PropertyMap.Serializer()).registerTypeAdapter(UUID.class, new UUIDTypeAdapter()).registerTypeAdapter(ProfileSearchResultsResponse.class, new ProfileSearchResultsResponse.Serializer()).create());
    }
}
