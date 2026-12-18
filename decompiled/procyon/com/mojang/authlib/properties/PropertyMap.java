// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.properties;

import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonParseException;
import java.util.Iterator;
import com.google.gson.JsonArray;
import java.util.Map;
import com.google.gson.JsonObject;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import com.google.gson.JsonElement;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ForwardingMultimap;

public class PropertyMap extends ForwardingMultimap<String, Property>
{
    public static final PropertyMap EMPTY;
    private final Multimap<String, Property> properties;
    
    public PropertyMap(final Multimap<String, Property> properties) {
        this.properties = (Multimap<String, Property>)ImmutableMultimap.copyOf((Multimap<?, ?>)properties);
    }
    
    @Override
    protected Multimap<String, Property> delegate() {
        return this.properties;
    }
    
    static {
        EMPTY = new PropertyMap((Multimap<String, Property>)ImmutableMultimap.of());
    }
    
    public static class Serializer implements JsonSerializer<PropertyMap>, JsonDeserializer<PropertyMap>
    {
        @Override
        public PropertyMap deserialize(final JsonElement json, final Type typeOfT, final JsonDeserializationContext context) throws JsonParseException {
            final ImmutableMultimap.Builder<String, Property> builder = ImmutableMultimap.builder();
            if (json instanceof final JsonObject object) {
                for (final Map.Entry<String, JsonElement> entry : object.entrySet()) {
                    if (entry.getValue() instanceof JsonArray) {
                        for (final JsonElement element : entry.getValue()) {
                            builder.put(entry.getKey(), new Property(entry.getKey(), element.getAsString()));
                        }
                    }
                }
            }
            else if (json instanceof final JsonArray array) {
                for (final JsonElement element2 : array) {
                    if (element2 instanceof final JsonObject object2) {
                        final String name = object2.getAsJsonPrimitive("name").getAsString();
                        final String value = object2.getAsJsonPrimitive("value").getAsString();
                        if (object2.has("signature")) {
                            builder.put(name, new Property(name, value, object2.getAsJsonPrimitive("signature").getAsString()));
                        }
                        else {
                            builder.put(name, new Property(name, value));
                        }
                    }
                }
            }
            return new PropertyMap(builder.build());
        }
        
        @Override
        public JsonElement serialize(final PropertyMap src, final Type typeOfSrc, final JsonSerializationContext context) {
            final JsonArray result = new JsonArray();
            for (final Property property : ((ForwardingMultimap<K, Property>)src).values()) {
                final JsonObject object = new JsonObject();
                object.addProperty("name", property.name());
                object.addProperty("value", property.value());
                final String signature = property.signature();
                if (signature != null) {
                    object.addProperty("signature", signature);
                }
                result.add(object);
            }
            return result;
        }
    }
}
