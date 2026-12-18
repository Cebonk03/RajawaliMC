/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer.collection.map;

import com.mojang.logging.LogUtils;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.configuration.serializer.collection.map.ThrowExceptions;
import io.papermc.paper.configuration.serializer.collection.map.WriteKeyBack;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;

public class MapSerializer
implements TypeSerializer.Annotated<Map<?, ?>> {
    public static final TypeToken<Map<?, ?>> TYPE = new TypeToken<Map<?, ?>>(){
        private static transient /* synthetic */ String sYGXDruXyV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    };
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private final boolean clearInvalids;
    private final TypeSerializer<Map<?, ?>> fallback;
    private static transient /* synthetic */ String TCXfbLLSbh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MapSerializer(boolean clearInvalids) {
        this.clearInvalids = clearInvalids;
        this.fallback = Objects.requireNonNull(TypeSerializerCollection.defaults().get(TYPE), "Could not find default Map<?, ?> serializer");
    }

    @Override
    public Map<?, ?> deserialize(AnnotatedType annotatedType, ConfigurationNode node) throws SerializationException {
        if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
            return this.fallback.deserialize(annotatedType, node);
        }
        LinkedHashMap<Object, Object> map = new LinkedHashMap<Object, Object>();
        Type type = annotatedType.getType();
        if (node.isMap()) {
            if (!(annotatedType instanceof AnnotatedParameterizedType)) {
                throw new SerializationException(type, "Raw types are not supported for collections");
            }
            AnnotatedParameterizedType annotatedParameterizedType = (AnnotatedParameterizedType)annotatedType;
            if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
                throw new SerializationException(type, "Map expected two type arguments!");
            }
            AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
            AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
            TypeSerializer<?> keySerializer = node.options().serializers().get(key);
            TypeSerializer<?> valueSerializer = node.options().serializers().get(value);
            if (keySerializer == null) {
                throw new SerializationException(type, "No type serializer available for key type " + String.valueOf(key));
            }
            if (valueSerializer == null) {
                throw new SerializationException(type, "No type serializer available for value type " + String.valueOf(value));
            }
            boolean writeKeyBack = key.isAnnotationPresent(WriteKeyBack.class);
            BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());
            HashSet<Object> keysToClear = new HashSet<Object>();
            for (Map.Entry<Object, ? extends ConfigurationNode> entry : node.childrenMap().entrySet()) {
                Object deserializedKey = this.deserialize(key.getType(), keySerializer, "key", keyNode.set(entry.getKey()), node.path());
                Object deserializedValue = this.deserialize(value.getType(), valueSerializer, "value", entry.getValue(), entry.getValue().path());
                if (deserializedKey == null || deserializedValue == null) continue;
                if (writeKeyBack && this.serialize(key.getType(), keySerializer, deserializedKey, "key", keyNode, node.path()) && !entry.getKey().equals(Objects.requireNonNull(keyNode.raw(), "Key must not be null!"))) {
                    keysToClear.add(entry.getKey());
                }
                map.put(deserializedKey, deserializedValue);
            }
            if (writeKeyBack) {
                for (Map.Entry<Object, ConfigurationNode> entry : keysToClear) {
                    node.node(entry).raw(null);
                }
            }
        }
        return map;
    }

    private @Nullable Object deserialize(Type type, TypeSerializer<?> serializer, String mapPart, ConfigurationNode node, NodePath path) {
        try {
            return serializer.deserialize(type, node);
        }
        catch (SerializationException ex) {
            ex.initPath(node::path);
            LOGGER.error("Could not deserialize {} {} into {} at {}: {}", mapPart, node.raw(), type, path, ex.rawMessage());
            return null;
        }
    }

    @Override
    public void serialize(AnnotatedType annotatedType, @Nullable Map<?, ?> obj, ConfigurationNode node) throws SerializationException {
        if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
            this.fallback.serialize(annotatedType, obj, node);
            return;
        }
        Type type = annotatedType.getType();
        if (!(annotatedType instanceof AnnotatedParameterizedType)) {
            throw new SerializationException(type, "Raw types are not supported for collections");
        }
        AnnotatedParameterizedType annotatedParameterizedType = (AnnotatedParameterizedType)annotatedType;
        if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
            throw new SerializationException(type, "Map expected two type arguments!");
        }
        AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
        AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
        TypeSerializer<?> keySerializer = node.options().serializers().get(key);
        TypeSerializer<?> valueSerializer = node.options().serializers().get(value);
        if (keySerializer == null) {
            throw new SerializationException(type, "No type serializer available for key type " + String.valueOf(key));
        }
        if (valueSerializer == null) {
            throw new SerializationException(type, "No type serializer available for value type " + String.valueOf(value));
        }
        if (obj == null || obj.isEmpty()) {
            node.set(Collections.emptyMap());
        } else {
            HashSet<Object> unvisitedKeys;
            if (node.empty()) {
                node.raw(Collections.emptyMap());
                unvisitedKeys = new HashSet();
            } else {
                unvisitedKeys = new HashSet<Object>(node.childrenMap().keySet());
            }
            BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());
            for (Map.Entry<?, ?> entry : obj.entrySet()) {
                if (!this.serialize(key.getType(), keySerializer, entry.getKey(), "key", keyNode, node.path())) continue;
                Object keyObj = Objects.requireNonNull(keyNode.raw(), "Key must not be null!");
                ConfigurationNode child = node.node(keyObj);
                this.serialize(value.getType(), valueSerializer, entry.getValue(), "value", child, child.path());
                unvisitedKeys.remove(keyObj);
            }
            if (this.clearInvalids) {
                for (Map.Entry<Object, Object> entry : unvisitedKeys) {
                    node.removeChild(entry);
                }
            }
        }
    }

    private boolean serialize(Type type, TypeSerializer serializer, Object object, String mapPart, ConfigurationNode node, NodePath path) {
        try {
            serializer.serialize(type, object, node);
            return true;
        }
        catch (SerializationException ex) {
            ex.initPath(node::path);
            LOGGER.error("Could not serialize {} {} from {} at {}: {}", mapPart, object, type, path, ex.rawMessage());
            return false;
        }
    }

    @Override
    public @Nullable Map<?, ?> emptyValue(AnnotatedType specificType, ConfigurationOptions options) {
        if (specificType.isAnnotationPresent(ThrowExceptions.class)) {
            return this.fallback.emptyValue(specificType, options);
        }
        return new LinkedHashMap();
    }
}

