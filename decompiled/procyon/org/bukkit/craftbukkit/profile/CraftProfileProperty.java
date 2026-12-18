// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.profile;

import com.google.gson.GsonBuilder;
import com.google.gson.Gson;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.net.Proxy;
import com.mojang.authlib.yggdrasil.ServicesKeyInfo;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import com.mojang.authlib.yggdrasil.ServicesKeyType;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.ServicesKeySet;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftProfileProperty
{
    private static final ServicesKeySet PUBLIC_KEYS;
    
    public static boolean hasValidSignature(final Property property) {
        return property.hasSignature() && CraftProfileProperty.PUBLIC_KEYS.keys(ServicesKeyType.PROFILE_PROPERTY).stream().anyMatch(key -> key.validateProperty(property));
    }
    
    private static String decodeBase64(final String encoded) {
        try {
            return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        }
        catch (final IllegalArgumentException e) {
            return null;
        }
    }
    
    public static JsonObject decodePropertyValue(final String encodedPropertyValue) {
        final String json = decodeBase64(encodedPropertyValue);
        if (json == null) {
            return null;
        }
        try {
            final JsonElement jsonElement = JsonParser.parseString(json);
            if (!jsonElement.isJsonObject()) {
                return null;
            }
            return jsonElement.getAsJsonObject();
        }
        catch (final JsonParseException e) {
            return null;
        }
    }
    
    public static String encodePropertyValue(final JsonObject propertyValue, final JsonFormatter formatter) {
        final String json = formatter.format(propertyValue);
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
    
    public static String toString(final Property property) {
        final StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("name=");
        builder.append(property.name());
        builder.append(", value=");
        builder.append(property.value());
        builder.append(", signature=");
        builder.append(property.signature());
        builder.append("}");
        return builder.toString();
    }
    
    public static int hashCode(final Property property) {
        int result = 1;
        result = 31 * result + Objects.hashCode(property.name());
        result = 31 * result + Objects.hashCode(property.value());
        result = 31 * result + Objects.hashCode(property.signature());
        return result;
    }
    
    public static boolean equals(final Property property, final Property other) {
        if (property == null || other == null) {
            return property == other;
        }
        return Objects.equals(property.value(), other.value()) && Objects.equals(property.name(), other.name()) && Objects.equals(property.signature(), other.signature());
    }
    
    public static Map<String, Object> serialize(final Property property) {
        final Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("name", property.name());
        map.put("value", property.value());
        if (property.hasSignature()) {
            map.put("signature", property.signature());
        }
        return map;
    }
    
    public static Property deserialize(final Map<?, ?> map) {
        final String name = ConfigSerializationUtil.getString(map, "name", false);
        final String value = ConfigSerializationUtil.getString(map, "value", false);
        final String signature = ConfigSerializationUtil.getString(map, "signature", true);
        return new Property(name, value, signature);
    }
    
    private CraftProfileProperty() {
    }
    
    static {
        try {
            PUBLIC_KEYS = new YggdrasilAuthenticationService(Proxy.NO_PROXY).getServicesKeySet();
        }
        catch (final Exception e) {
            throw new Error("Could not load yggdrasil_session_pubkey.der! This indicates a bug.");
        }
    }
    
    public interface JsonFormatter
    {
        public static final JsonFormatter COMPACT = new JsonFormatter() {
            private final Gson gson = new GsonBuilder().create();
            
            @Override
            public String format(final JsonElement jsonElement) {
                return this.gson.toJson(jsonElement);
            }
        };
        
        String format(final JsonElement p0);
    }
}
