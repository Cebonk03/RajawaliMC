// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.serializer;

import org.spongepowered.configurate.util.CheckedConsumer;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.spongepowered.configurate.ConfigurationOptions;
import java.util.function.Supplier;
import java.util.Objects;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.Type;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.util.Collection;
import com.google.common.collect.ImmutableCollection;

public abstract class ImmutableCollectionSerializer<B extends ImmutableCollection.Builder<?>, T extends Collection<?>> implements TypeSerializer<T>
{
    protected ImmutableCollectionSerializer() {
    }
    
    public final T deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
        final Type entryType = this.elementType(type);
        final TypeSerializer<?> entrySerial = (TypeSerializer<?>)node.options().serializers().get(entryType);
        if (entrySerial == null) {
            throw new SerializationException(node, entryType, "No applicable type serializer for type");
        }
        if (node.isList()) {
            final List<? extends ConfigurationNode> values = node.childrenList();
            final B builder = this.createNew(values.size());
            for (final ConfigurationNode value : values) {
                try {
                    this.deserializeSingle(builder, entrySerial.deserialize(entryType, value));
                }
                catch (final SerializationException ex) {
                    final SerializationException ex2 = ex;
                    final ConfigurationNode obj = value;
                    Objects.requireNonNull(obj);
                    ex2.initPath((Supplier)obj::path);
                    throw ex;
                }
            }
            return (T)builder.build();
        }
        final Object unwrappedVal = node.raw();
        if (unwrappedVal != null) {
            final B builder = this.createNew(1);
            this.deserializeSingle(builder, entrySerial.deserialize(entryType, node));
            return (T)builder.build();
        }
        return this.emptyValue(type, null);
    }
    
    public final void serialize(final Type type, final T obj, final ConfigurationNode node) throws SerializationException {
        final Type entryType = this.elementType(type);
        final TypeSerializer entrySerial = node.options().serializers().get(entryType);
        if (entrySerial == null) {
            throw new SerializationException(node, entryType, "No applicable type serializer for type");
        }
        node.raw((Object)Collections.emptyList());
        if (obj != null) {
            this.forEachElement(obj, (CheckedConsumer<Object, SerializationException>)(el -> {
                final ConfigurationNode child = node.appendListNode();
                try {
                    entrySerial.serialize(entryType, el, child);
                }
                catch (final SerializationException ex) {
                    final SerializationException ex2 = ex;
                    final ConfigurationNode obj = child;
                    Objects.requireNonNull(obj);
                    ex2.initPath((Supplier)obj::path);
                    throw ex;
                }
            }));
        }
    }
    
    public T emptyValue(final Type specificType, final ConfigurationOptions options) {
        return (T)this.createNew(0).build();
    }
    
    protected abstract Type elementType(final Type p0) throws SerializationException;
    
    protected abstract B createNew(final int p0);
    
    protected abstract void forEachElement(final T p0, final CheckedConsumer<Object, SerializationException> p1) throws SerializationException;
    
    protected abstract void deserializeSingle(final B p0, final Object p1) throws SerializationException;
}
