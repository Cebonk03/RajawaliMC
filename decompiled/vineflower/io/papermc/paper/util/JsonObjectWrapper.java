package io.papermc.paper.util;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record JsonObjectWrapper(JsonObject element) implements ConfigurationSerializable {
   private static final String KEY = "value";
   private static final Gson GSON = new Gson();

   public JsonObjectWrapper(JsonElement element) {
      this(element.getAsJsonObject());
   }

   public JsonObjectWrapper(Map<String, Object> input) {
      this(JsonParser.parseString((String)input.get("value")).getAsJsonObject());
   }

   @Override
   public Map<String, Object> serialize() {
      return Map.of("value", GSON.toJson(this.element));
   }

   static {
      ConfigurationSerialization.registerClass(JsonObjectWrapper.class);
   }
}
