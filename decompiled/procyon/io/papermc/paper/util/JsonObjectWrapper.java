// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import org.bukkit.configuration.serialization.ConfigurationSerialization;
import com.google.gson.JsonParser;
import java.util.Map;
import com.google.gson.JsonElement;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.jspecify.annotations.NullMarked;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@NullMarked
record JsonObjectWrapper(JsonObject element) implements ConfigurationSerializable {
    private static final String KEY = "value";
    private static final Gson GSON;
    
    public JsonObjectWrapper(final JsonElement element) {
        this(element.getAsJsonObject());
    }
    
    public JsonObjectWrapper(final Map<String, Object> input) {
        this(JsonParser.parseString(input.get("value")).getAsJsonObject());
    }
    
    @Override
    public Map<String, Object> serialize() {
        return (Map<String, Object>)Map.of("value", JsonObjectWrapper.GSON.toJson(this.element));
    }
    
    static {
        GSON = new Gson();
        ConfigurationSerialization.registerClass(JsonObjectWrapper.class);
    }
}
