package io.papermc.paper.configuration.serializer.collection.map;

import com.mojang.logging.LogUtils;
import io.leangen.geantyref.TypeToken;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.serialize.TypeSerializer.Annotated;

public class MapSerializer implements Annotated<Map<?, ?>> {
   public static final TypeToken<Map<?, ?>> TYPE = new TypeToken<Map<?, ?>>() {};
   private static final Logger LOGGER = LogUtils.getClassLogger();
   private final boolean clearInvalids;
   private final TypeSerializer<Map<?, ?>> fallback;

   public MapSerializer(boolean clearInvalids) {
      this.clearInvalids = clearInvalids;
      this.fallback = Objects.requireNonNull(TypeSerializerCollection.defaults().get(TYPE), "Could not find default Map<?, ?> serializer");
   }

   public Map<?, ?> deserialize(AnnotatedType annotatedType, ConfigurationNode node) throws SerializationException {
      if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
         return this.fallback.deserialize(annotatedType, node);
      }

      Map<Object, Object> map = new LinkedHashMap<>();
      Type type = annotatedType.getType();
      if (node.isMap()) {
         if (!(annotatedType instanceof AnnotatedParameterizedType annotatedParameterizedType)) {
            throw new SerializationException(type, "Raw types are not supported for collections");
         }

         if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
            throw new SerializationException(type, "Map expected two type arguments!");
         }

         AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
         AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
         TypeSerializer<?> keySerializer = node.options().serializers().get(key);
         TypeSerializer<?> valueSerializer = node.options().serializers().get(value);
         if (keySerializer == null) {
            throw new SerializationException(type, "No type serializer available for key type " + key);
         }

         if (valueSerializer == null) {
            throw new SerializationException(type, "No type serializer available for value type " + value);
         }

         boolean writeKeyBack = key.isAnnotationPresent(WriteKeyBack.class);
         BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());
         Set<Object> keysToClear = new HashSet<>();

         for (Entry<Object, ? extends ConfigurationNode> ent : node.childrenMap().entrySet()) {
            Object deserializedKey = this.deserialize(key.getType(), keySerializer, "key", keyNode.set(ent.getKey()), node.path());
            Object deserializedValue = this.deserialize(value.getType(), valueSerializer, "value", ent.getValue(), ent.getValue().path());
            if (deserializedKey != null && deserializedValue != null) {
               if (writeKeyBack
                  && this.serialize(key.getType(), keySerializer, deserializedKey, "key", keyNode, node.path())
                  && !ent.getKey().equals(Objects.requireNonNull(keyNode.raw(), "Key must not be null!"))) {
                  keysToClear.add(ent.getKey());
               }

               map.put(deserializedKey, deserializedValue);
            }
         }

         if (writeKeyBack) {
            for (Object keyToClear : keysToClear) {
               node.node(keyToClear).raw(null);
            }
         }
      }

      return map;
   }

   private @Nullable Object deserialize(Type type, TypeSerializer<?> serializer, String mapPart, ConfigurationNode node, NodePath path) {
      try {
         return serializer.deserialize(type, node);
      } catch (SerializationException ex) {
         ex.initPath(node::path);
         LOGGER.error("Could not deserialize {} {} into {} at {}: {}", mapPart, node.raw(), type, path, ex.rawMessage());
         return null;
      }
   }

   public void serialize(AnnotatedType annotatedType, @Nullable Map<?, ?> obj, ConfigurationNode node) throws SerializationException {
      if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
         this.fallback.serialize(annotatedType, obj, node);
      } else {
         Type type = annotatedType.getType();
         if (annotatedType instanceof AnnotatedParameterizedType annotatedParameterizedType) {
            if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
               throw new SerializationException(type, "Map expected two type arguments!");
            }

            AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
            AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
            TypeSerializer<?> keySerializer = node.options().serializers().get(key);
            TypeSerializer<?> valueSerializer = node.options().serializers().get(value);
            if (keySerializer == null) {
               throw new SerializationException(type, "No type serializer available for key type " + key);
            }

            if (valueSerializer == null) {
               throw new SerializationException(type, "No type serializer available for value type " + value);
            }

            if (obj != null && !obj.isEmpty()) {
               Set<Object> unvisitedKeys;
               if (node.empty()) {
                  node.raw(Collections.emptyMap());
                  unvisitedKeys = new HashSet<>();
               } else {
                  unvisitedKeys = new HashSet<>(node.childrenMap().keySet());
               }

               BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());

               for (Entry<?, ?> ent : obj.entrySet()) {
                  if (this.serialize(key.getType(), keySerializer, ent.getKey(), "key", keyNode, node.path())) {
                     Object keyObj = Objects.requireNonNull(keyNode.raw(), "Key must not be null!");
                     ConfigurationNode child = node.node(keyObj);
                     this.serialize(value.getType(), valueSerializer, ent.getValue(), "value", child, child.path());
                     unvisitedKeys.remove(keyObj);
                  }
               }

               if (this.clearInvalids) {
                  for (Object unusedChild : unvisitedKeys) {
                     node.removeChild(unusedChild);
                  }
               }
            } else {
               node.set(Collections.emptyMap());
            }
         } else {
            throw new SerializationException(type, "Raw types are not supported for collections");
         }
      }
   }

   private boolean serialize(Type type, TypeSerializer serializer, Object object, String mapPart, ConfigurationNode node, NodePath path) {
      try {
         serializer.serialize(type, object, node);
         return true;
      } catch (SerializationException ex) {
         ex.initPath(node::path);
         LOGGER.error("Could not serialize {} {} from {} at {}: {}", mapPart, object, type, path, ex.rawMessage());
         return false;
      }
   }

   public @Nullable Map<?, ?> emptyValue(AnnotatedType specificType, ConfigurationOptions options) {
      return specificType.isAnnotationPresent(ThrowExceptions.class) ? this.fallback.emptyValue(specificType, options) : new LinkedHashMap();
   }
}
