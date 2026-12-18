package io.papermc.paper.configuration.transformation.global.versioned;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.VersionedBuilder;

public class V30_PacketIds implements TransformAction {
   public static final V30_PacketIds INSTANCE = new V30_PacketIds();
   private static final int VERSION = 30;
   private static final Gson GSON = new Gson();
   private static final Map<String, Identifier> MOJANG_TO_ID;

   public static void apply(VersionedBuilder builder) {
      builder.addVersion(
         30,
         ConfigurationTransformation.builder()
            .addAction(NodePath.path("packet-limiter", "overrides", ConfigurationTransformation.WILDCARD_OBJECT), INSTANCE)
            .build()
      );
   }

   private V30_PacketIds() {
   }

   @Override
   public Object @Nullable [] visitPath(NodePath path, ConfigurationNode value) {
      String oldClassName = path.get(path.size() - 1).toString();
      return MOJANG_TO_ID.containsKey(oldClassName) ? path.with(path.size() - 1, MOJANG_TO_ID.get(oldClassName).toString()).array() : null;
   }

   static {
      ImmutableMap.Builder<String, Identifier> builder2 = ImmutableMap.builder();
      InputStream input = V30_PacketIds.class.getResourceAsStream("/config-data/packet-limiter-upgrade-data.json");
      if (input == null) {
         throw new RuntimeException("Failed to load packet limiter upgrade data");
      }

      try (Reader reader = new InputStreamReader(new BufferedInputStream(input))) {
         for (JsonElement element : GSON.fromJson(reader, JsonArray.class)) {
            JsonObject obj = element.getAsJsonObject();
            builder2.put(obj.get("simple_class_name").getAsString(), Identifier.parse(obj.get("id").getAsString()));
         }
      } catch (IOException e) {
         throw new RuntimeException("Failed to load packet limiter upgrade data", e);
      }

      MOJANG_TO_ID = builder2.build();
   }
}
