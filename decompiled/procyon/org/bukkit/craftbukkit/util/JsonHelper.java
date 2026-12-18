// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import com.google.gson.JsonPrimitive;
import javax.annotation.Nullable;
import com.google.gson.JsonElement;
import javax.annotation.Nonnull;
import com.google.gson.JsonObject;

public final class JsonHelper
{
    @Nullable
    public static JsonObject getObjectOrNull(@Nonnull final JsonObject parent, @Nonnull final String key) {
        final JsonElement element = parent.get(key);
        return (element instanceof JsonObject) ? ((JsonObject)element) : null;
    }
    
    @Nonnull
    public static JsonObject getOrCreateObject(@Nonnull final JsonObject parent, @Nonnull final String key) {
        JsonObject jsonObject = getObjectOrNull(parent, key);
        if (jsonObject == null) {
            jsonObject = new JsonObject();
            parent.add(key, jsonObject);
        }
        return jsonObject;
    }
    
    @Nullable
    public static JsonPrimitive getPrimitiveOrNull(@Nonnull final JsonObject parent, @Nonnull final String key) {
        final JsonElement element = parent.get(key);
        return (element instanceof JsonPrimitive) ? ((JsonPrimitive)element) : null;
    }
    
    @Nullable
    public static String getStringOrNull(final JsonObject parent, final String key) {
        final JsonPrimitive primitive = getPrimitiveOrNull(parent, key);
        return (primitive != null) ? primitive.getAsString() : null;
    }
    
    public static void setOrRemove(@Nonnull final JsonObject parent, @Nonnull final String key, @Nullable final JsonElement value) {
        if (value == null) {
            parent.remove(key);
        }
        else {
            parent.add(key, value);
        }
    }
    
    private JsonHelper() {
    }
}
