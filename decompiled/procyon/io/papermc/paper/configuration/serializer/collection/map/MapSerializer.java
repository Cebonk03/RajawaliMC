// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.collection.map;

import com.mojang.logging.LogUtils;
import org.spongepowered.configurate.ConfigurationOptions;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Supplier;
import org.spongepowered.configurate.NodePath;
import java.util.Iterator;
import java.util.Set;
import java.lang.reflect.Type;
import java.util.HashSet;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.AnnotatedParameterizedType;
import java.util.LinkedHashMap;
import java.lang.annotation.Annotation;
import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.AnnotatedType;
import java.util.Objects;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.slf4j.Logger;
import io.leangen.geantyref.TypeToken;
import java.util.Map;
import org.spongepowered.configurate.serialize.TypeSerializer;

public class MapSerializer implements TypeSerializer.Annotated<Map<?, ?>>
{
    public static final TypeToken<Map<?, ?>> TYPE;
    private static final Logger LOGGER;
    private final boolean clearInvalids;
    private final TypeSerializer<Map<?, ?>> fallback;
    
    public MapSerializer(final boolean clearInvalids) {
        this.clearInvalids = clearInvalids;
        this.fallback = (TypeSerializer<Map<?, ?>>)Objects.requireNonNull(TypeSerializerCollection.defaults().get((TypeToken)MapSerializer.TYPE), "Could not find default Map<?, ?> serializer");
    }
    
    public Map<?, ?> deserialize(final AnnotatedType annotatedType, final ConfigurationNode node) throws SerializationException {
        if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
            return (Map)this.fallback.deserialize(annotatedType, node);
        }
        final Map<Object, Object> map = new LinkedHashMap<Object, Object>();
        final Type type = annotatedType.getType();
        if (node.isMap()) {
            if (!(annotatedType instanceof AnnotatedParameterizedType)) {
                throw new SerializationException(type, "Raw types are not supported for collections");
            }
            final AnnotatedParameterizedType annotatedParameterizedType = (AnnotatedParameterizedType)annotatedType;
            if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
                throw new SerializationException(type, "Map expected two type arguments!");
            }
            final AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
            final AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
            final TypeSerializer<?> keySerializer = (TypeSerializer<?>)node.options().serializers().get(key);
            final TypeSerializer<?> valueSerializer = (TypeSerializer<?>)node.options().serializers().get(value);
            if (keySerializer == null) {
                throw new SerializationException(type, "No type serializer available for key type " + String.valueOf(key));
            }
            if (valueSerializer == null) {
                throw new SerializationException(type, "No type serializer available for value type " + String.valueOf(value));
            }
            final boolean writeKeyBack = key.isAnnotationPresent(WriteKeyBack.class);
            final BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());
            final Set<Object> keysToClear = new HashSet<Object>();
            for (final Map.Entry<Object, ? extends ConfigurationNode> ent : node.childrenMap().entrySet()) {
                final Object deserializedKey = this.deserialize(key.getType(), keySerializer, "key", (ConfigurationNode)keyNode.set(ent.getKey()), node.path());
                final Object deserializedValue = this.deserialize(value.getType(), valueSerializer, "value", (ConfigurationNode)ent.getValue(), ((ConfigurationNode)ent.getValue()).path());
                if (deserializedKey != null) {
                    if (deserializedValue == null) {
                        continue;
                    }
                    if (writeKeyBack && this.serialize(key.getType(), keySerializer, deserializedKey, "key", (ConfigurationNode)keyNode, node.path()) && !ent.getKey().equals(Objects.requireNonNull(keyNode.raw(), "Key must not be null!"))) {
                        keysToClear.add(ent.getKey());
                    }
                    map.put(deserializedKey, deserializedValue);
                }
            }
            if (writeKeyBack) {
                for (final Object keyToClear : keysToClear) {
                    node.node(new Object[] { keyToClear }).raw((Object)null);
                }
            }
        }
        return map;
    }
    
    private Object deserialize(final Type type, final TypeSerializer<?> serializer, final String mapPart, final ConfigurationNode node, final NodePath path) {
        try {
            return serializer.deserialize(type, node);
        }
        catch (final SerializationException ex) {
            final SerializationException ex2 = ex;
            Objects.requireNonNull(node);
            ex2.initPath((Supplier)node::path);
            MapSerializer.LOGGER.error("Could not deserialize {} {} into {} at {}: {}", mapPart, node.raw(), type, path, ex.rawMessage());
            return null;
        }
    }
    
    public void serialize(final AnnotatedType annotatedType, final Map<?, ?> obj, final ConfigurationNode node) throws SerializationException {
        if (annotatedType.isAnnotationPresent(ThrowExceptions.class)) {
            this.fallback.serialize(annotatedType, (Object)obj, node);
            return;
        }
        final Type type = annotatedType.getType();
        if (!(annotatedType instanceof AnnotatedParameterizedType)) {
            throw new SerializationException(type, "Raw types are not supported for collections");
        }
        final AnnotatedParameterizedType annotatedParameterizedType = (AnnotatedParameterizedType)annotatedType;
        if (annotatedParameterizedType.getAnnotatedActualTypeArguments().length != 2) {
            throw new SerializationException(type, "Map expected two type arguments!");
        }
        final AnnotatedType key = annotatedParameterizedType.getAnnotatedActualTypeArguments()[0];
        final AnnotatedType value = annotatedParameterizedType.getAnnotatedActualTypeArguments()[1];
        final TypeSerializer<?> keySerializer = (TypeSerializer<?>)node.options().serializers().get(key);
        final TypeSerializer<?> valueSerializer = (TypeSerializer<?>)node.options().serializers().get(value);
        if (keySerializer == null) {
            throw new SerializationException(type, "No type serializer available for key type " + String.valueOf(key));
        }
        if (valueSerializer == null) {
            throw new SerializationException(type, "No type serializer available for value type " + String.valueOf(value));
        }
        if (obj == null || obj.isEmpty()) {
            node.set((Object)Collections.emptyMap());
        }
        else {
            Set<Object> unvisitedKeys;
            if (node.empty()) {
                node.raw((Object)Collections.emptyMap());
                unvisitedKeys = new HashSet<Object>();
            }
            else {
                unvisitedKeys = new HashSet<Object>(node.childrenMap().keySet());
            }
            final BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());
            for (final Map.Entry<?, ?> ent : obj.entrySet()) {
                if (!this.serialize(key.getType(), keySerializer, ent.getKey(), "key", (ConfigurationNode)keyNode, node.path())) {
                    continue;
                }
                final Object keyObj = Objects.requireNonNull(keyNode.raw(), "Key must not be null!");
                final ConfigurationNode child = node.node(new Object[] { keyObj });
                this.serialize(value.getType(), valueSerializer, ent.getValue(), "value", child, child.path());
                unvisitedKeys.remove(keyObj);
            }
            if (this.clearInvalids) {
                for (final Object unusedChild : unvisitedKeys) {
                    node.removeChild(unusedChild);
                }
            }
        }
    }
    
    private boolean serialize(final Type type, final TypeSerializer serializer, final Object object, final String mapPart, final ConfigurationNode node, final NodePath path) {
        try {
            serializer.serialize(type, object, node);
            return true;
        }
        catch (final SerializationException ex) {
            final SerializationException ex2 = ex;
            Objects.requireNonNull(node);
            ex2.initPath((Supplier)node::path);
            MapSerializer.LOGGER.error("Could not serialize {} {} from {} at {}: {}", mapPart, object, type, path, ex.rawMessage());
            return false;
        }
    }
    
    public Map<?, ?> emptyValue(final AnnotatedType specificType, final ConfigurationOptions options) {
        if (specificType.isAnnotationPresent(ThrowExceptions.class)) {
            return (Map)this.fallback.emptyValue(specificType, options);
        }
        return new LinkedHashMap<Object, Object>();
    }
    
    static {
        TYPE = new TypeToken<Map<?, ?>>() {};
        LOGGER = LogUtils.getClassLogger();
    }
}
