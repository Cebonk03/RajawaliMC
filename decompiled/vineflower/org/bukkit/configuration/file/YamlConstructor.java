package org.bukkit.configuration.file;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.constructor.SafeConstructor.ConstructYamlMap;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tag;

public class YamlConstructor extends SafeConstructor {
   @Deprecated(since = "1.19.4")
   public YamlConstructor() {
      this(new LoaderOptions());
   }

   public YamlConstructor(@NotNull LoaderOptions loaderOptions) {
      super(loaderOptions);
      this.yamlConstructors.put(Tag.MAP, new YamlConstructor.ConstructCustomObject());
   }

   @Override
   public void flattenMapping(@NotNull MappingNode node) {
      super.flattenMapping(node);
   }

   @Nullable
   public Object construct(@NotNull Node node) {
      return this.constructObject(node);
   }

   private class ConstructCustomObject extends ConstructYamlMap {
      private ConstructCustomObject() {
         super(YamlConstructor.this);
      }

      @Nullable
      @Override
      public Object construct(@NotNull Node node) {
         if (node.isTwoStepsConstruction()) {
            throw new YAMLException("Unexpected referential mapping structure. Node: " + node);
         }

         Map<?, ?> raw = (Map<?, ?>)super.construct(node);
         if (!raw.containsKey("==")) {
            return raw;
         }

         Map<String, Object> typed = new LinkedHashMap<>(raw.size());

         for (Entry<?, ?> entry : raw.entrySet()) {
            typed.put(entry.getKey().toString(), entry.getValue());
         }

         try {
            return ConfigurationSerialization.deserializeObject(typed);
         } catch (IllegalArgumentException ex) {
            throw new YAMLException("Could not deserialize object", ex);
         }
      }

      @Override
      public void construct2ndStep(@NotNull Node node, @NotNull Object object) {
         throw new YAMLException("Unexpected referential mapping structure. Node: " + node);
      }
   }
}
