// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer.collection.map;

import io.leangen.geantyref.TypeFactory;
import java.lang.reflect.Type;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.ParameterizedType;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.Collections;
import java.lang.reflect.AnnotatedParameterizedType;
import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.AnnotatedType;
import java.util.function.Function;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.util.Map;

public abstract class FastutilMapSerializer<M extends Map<?, ?>> implements TypeSerializer.Annotated<M>
{
    private final Function<? super Map, ? extends M> factory;
    
    protected FastutilMapSerializer(final Function<? super Map, ? extends M> factory) {
        this.factory = factory;
    }
    
    public M deserialize(final AnnotatedType annotatedType, final ConfigurationNode node) throws SerializationException {
        final Map map = (Map)node.get(this.createAnnotatedMapType((AnnotatedParameterizedType)annotatedType));
        return (M)this.factory.apply((map == null) ? Collections.emptyMap() : map);
    }
    
    public void serialize(final AnnotatedType annotatedType, final M obj, final ConfigurationNode node) throws SerializationException {
        if (obj == null || obj.isEmpty()) {
            node.raw((Object)null);
        }
        else {
            final AnnotatedType baseMapType = this.createAnnotatedMapType((AnnotatedParameterizedType)annotatedType);
            node.set(baseMapType, (Object)obj);
        }
    }
    
    private AnnotatedType createAnnotatedMapType(final AnnotatedParameterizedType type) {
        final Type baseType = this.createBaseMapType((ParameterizedType)type.getType());
        return GenericTypeReflector.annotate(baseType, type.getAnnotations());
    }
    
    protected abstract Type createBaseMapType(final ParameterizedType p0);
    
    public static final class SomethingToPrimitive<M extends Map<?, ?>> extends FastutilMapSerializer<M>
    {
        private final Type primitiveType;
        
        public SomethingToPrimitive(final Function<Map, ? extends M> factory, final Type primitiveType) {
            super(factory);
            this.primitiveType = primitiveType;
        }
        
        @Override
        protected Type createBaseMapType(final ParameterizedType type) {
            return TypeFactory.parameterizedClass((Class)Map.class, new Type[] { type.getActualTypeArguments()[0], GenericTypeReflector.box(this.primitiveType) });
        }
    }
    
    public static final class PrimitiveToSomething<M extends Map<?, ?>> extends FastutilMapSerializer<M>
    {
        private final Type primitiveType;
        
        public PrimitiveToSomething(final Function<Map, ? extends M> factory, final Type primitiveType) {
            super(factory);
            this.primitiveType = primitiveType;
        }
        
        @Override
        protected Type createBaseMapType(final ParameterizedType type) {
            return TypeFactory.parameterizedClass((Class)Map.class, new Type[] { GenericTypeReflector.box(this.primitiveType), type.getActualTypeArguments()[0] });
        }
    }
    
    public static final class SomethingToSomething<M extends Map<?, ?>> extends FastutilMapSerializer<M>
    {
        public SomethingToSomething(final Function<? super Map, ? extends M> factory) {
            super(factory);
        }
        
        @Override
        protected Type createBaseMapType(final ParameterizedType type) {
            return TypeFactory.parameterizedClass((Class)Map.class, new Type[] { type.getActualTypeArguments()[0], type.getActualTypeArguments()[1] });
        }
    }
}
