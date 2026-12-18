/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer.collection.map;

import io.leangen.geantyref.GenericTypeReflector;
import io.leangen.geantyref.TypeFactory;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

public abstract class FastutilMapSerializer<M extends Map<?, ?>>
implements TypeSerializer.Annotated<M> {
    private final Function<? super Map, ? extends M> factory;

    protected FastutilMapSerializer(Function<? super Map, ? extends M> factory) {
        this.factory = factory;
    }

    @Override
    public M deserialize(AnnotatedType annotatedType, ConfigurationNode node) throws SerializationException {
        Map map = (Map)node.get(this.createAnnotatedMapType((AnnotatedParameterizedType)annotatedType));
        return (M)((Map)this.factory.apply(map == null ? Collections.emptyMap() : map));
    }

    @Override
    public void serialize(AnnotatedType annotatedType, @Nullable M obj, ConfigurationNode node) throws SerializationException {
        if (obj == null || obj.isEmpty()) {
            node.raw(null);
        } else {
            AnnotatedType baseMapType = this.createAnnotatedMapType((AnnotatedParameterizedType)annotatedType);
            node.set(baseMapType, obj);
        }
    }

    private AnnotatedType createAnnotatedMapType(AnnotatedParameterizedType type) {
        Type baseType = this.createBaseMapType((ParameterizedType)type.getType());
        return GenericTypeReflector.annotate(baseType, type.getAnnotations());
    }

    protected abstract Type createBaseMapType(ParameterizedType var1);

    public static final class SomethingToSomething<M extends Map<?, ?>>
    extends FastutilMapSerializer<M> {
        private static transient /* synthetic */ String SgteBcAQvD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public SomethingToSomething(Function<? super Map, ? extends M> factory) {
            super(factory);
        }

        @Override
        protected Type createBaseMapType(ParameterizedType type) {
            return TypeFactory.parameterizedClass(Map.class, type.getActualTypeArguments()[0], type.getActualTypeArguments()[1]);
        }
    }

    public static final class PrimitiveToSomething<M extends Map<?, ?>>
    extends FastutilMapSerializer<M> {
        private final Type primitiveType;
        private static transient /* synthetic */ String JUKHZpbDSK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PrimitiveToSomething(Function<Map, ? extends M> factory, Type primitiveType) {
            super(factory);
            this.primitiveType = primitiveType;
        }

        @Override
        protected Type createBaseMapType(ParameterizedType type) {
            return TypeFactory.parameterizedClass(Map.class, GenericTypeReflector.box(this.primitiveType), type.getActualTypeArguments()[0]);
        }
    }

    public static final class SomethingToPrimitive<M extends Map<?, ?>>
    extends FastutilMapSerializer<M> {
        private final Type primitiveType;
        private static transient /* synthetic */ String nHUECUhOVa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public SomethingToPrimitive(Function<Map, ? extends M> factory, Type primitiveType) {
            super(factory);
            this.primitiveType = primitiveType;
        }

        @Override
        protected Type createBaseMapType(ParameterizedType type) {
            return TypeFactory.parameterizedClass(Map.class, type.getActualTypeArguments()[0], GenericTypeReflector.box(this.primitiveType));
        }
    }
}

