// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.serializer;

import java.util.Collection;
import com.google.common.collect.ImmutableCollection;
import java.util.Iterator;
import org.spongepowered.configurate.util.CheckedConsumer;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import com.google.common.collect.ImmutableList;

public class ImmutableListSerializer extends ImmutableCollectionSerializer<ImmutableList.Builder<?>, List<?>>
{
    @Override
    protected Type elementType(final Type containerType) throws SerializationException {
        if (!(containerType instanceof ParameterizedType)) {
            throw new SerializationException(containerType, "Raw types are not supported for collections");
        }
        return ((ParameterizedType)containerType).getActualTypeArguments()[0];
    }
    
    @Override
    protected ImmutableList.Builder<?> createNew(final int size) {
        return ImmutableList.builderWithExpectedSize(size);
    }
    
    @Override
    protected void forEachElement(final List<?> collection, final CheckedConsumer<Object, SerializationException> action) throws SerializationException {
        for (final Object obj : collection) {
            action.accept(obj);
        }
    }
    
    @Override
    protected void deserializeSingle(final ImmutableList.Builder<?> builder, final Object deserialized) throws SerializationException {
        if (deserialized == null) {
            return;
        }
        builder.add(deserialized);
    }
}
