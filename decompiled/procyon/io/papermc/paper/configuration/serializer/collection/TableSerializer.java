// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.collection;

import com.google.common.collect.ImmutableTable;
import org.spongepowered.configurate.ConfigurationOptions;
import java.util.Objects;
import java.util.Iterator;
import org.spongepowered.configurate.BasicConfigurationNode;
import java.lang.annotation.Annotation;
import io.leangen.geantyref.TypeFactory;
import java.lang.reflect.Type;
import java.util.Map;
import java.lang.reflect.ParameterizedType;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.AnnotatedParameterizedType;
import com.google.common.collect.HashBasedTable;
import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.AnnotatedType;
import com.google.common.collect.Table;
import org.spongepowered.configurate.serialize.TypeSerializer;

public class TableSerializer implements TypeSerializer.Annotated<Table<?, ?, ?>>
{
    private static final int ROW_TYPE_ARGUMENT_INDEX = 0;
    private static final int COLUMN_TYPE_ARGUMENT_INDEX = 1;
    private static final int VALUE_TYPE_ARGUMENT_INDEX = 2;
    
    public Table<?, ?, ?> deserialize(final AnnotatedType type, final ConfigurationNode node) throws SerializationException {
        final Table<?, ?, ?> table = HashBasedTable.create();
        if (!node.empty() && node.isMap()) {
            this.deserialize0(table, (AnnotatedParameterizedType)type, node);
        }
        return table;
    }
    
    private <R, C, V> void deserialize0(final Table<R, C, V> table, final AnnotatedParameterizedType type, final ConfigurationNode node) throws SerializationException {
        final AnnotatedType rowType = type.getAnnotatedActualTypeArguments()[0];
        final AnnotatedType columnType = type.getAnnotatedActualTypeArguments()[1];
        final AnnotatedType valueType = type.getAnnotatedActualTypeArguments()[2];
        final TypeSerializer<R> rowKeySerializer = (TypeSerializer<R>)node.options().serializers().get(rowType);
        if (rowKeySerializer == null) {
            throw new SerializationException("Could not find serializer for table row type " + String.valueOf(rowType));
        }
        final ParameterizedType mapType = (ParameterizedType)TypeFactory.parameterizedClass((Class)Map.class, new Type[] { columnType.getType(), valueType.getType() });
        final AnnotatedParameterizedType annotatedMapType = TypeFactory.parameterizedAnnotatedType(mapType, type.getAnnotations(), new Annotation[][] { columnType.getAnnotations(), valueType.getAnnotations() });
        final TypeSerializer<Map<C, V>> columnValueSerializer = (TypeSerializer<Map<C, V>>)node.options().serializers().get((AnnotatedType)annotatedMapType);
        if (columnValueSerializer == null) {
            throw new SerializationException("Could not find serializer for table column-value map " + String.valueOf(type));
        }
        final BasicConfigurationNode rowKeyNode = BasicConfigurationNode.root(node.options());
        for (final Object key : node.childrenMap().keySet()) {
            final R rowKey = (R)rowKeySerializer.deserialize(rowType, (ConfigurationNode)rowKeyNode.set(key));
            final Map<C, V> map = (Map<C, V>)columnValueSerializer.deserialize((Type)mapType, node.node(new Object[] { rowKeyNode.raw() }));
            map.forEach((column, value) -> table.put(rowKey, column, value));
        }
    }
    
    public void serialize(final AnnotatedType type, final Table<?, ?, ?> obj, final ConfigurationNode node) throws SerializationException {
        if (obj != null) {
            this.serialize0(obj, (AnnotatedParameterizedType)type, node);
        }
    }
    
    private <R, C, V> void serialize0(final Table<R, C, V> table, final AnnotatedParameterizedType type, final ConfigurationNode node) throws SerializationException {
        final AnnotatedType rowType = type.getAnnotatedActualTypeArguments()[0];
        final AnnotatedType columnType = type.getAnnotatedActualTypeArguments()[1];
        final AnnotatedType valueType = type.getAnnotatedActualTypeArguments()[2];
        final TypeSerializer rowKeySerializer = node.options().serializers().get(rowType);
        if (rowKeySerializer == null) {
            throw new SerializationException("Could not find a serializer for table row type " + String.valueOf(rowType));
        }
        final BasicConfigurationNode rowKeyNode = BasicConfigurationNode.root(node.options());
        for (final R key : table.rowKeySet()) {
            rowKeySerializer.serialize(rowType, (Object)key, (ConfigurationNode)rowKeyNode.set((Object)key));
            final Object keyObj = Objects.requireNonNull(rowKeyNode.raw());
            final ParameterizedType mapType = (ParameterizedType)TypeFactory.parameterizedClass((Class)Map.class, new Type[] { columnType.getType(), valueType.getType() });
            final AnnotatedParameterizedType annotatedMapType = TypeFactory.parameterizedAnnotatedType(mapType, type.getAnnotations(), new Annotation[][] { columnType.getAnnotations(), valueType.getAnnotations() });
            node.node(new Object[] { keyObj }).set((AnnotatedType)annotatedMapType, (Object)table.row(key));
        }
    }
    
    public Table<?, ?, ?> emptyValue(final Type specificType, final ConfigurationOptions options) {
        return ImmutableTable.of();
    }
}
