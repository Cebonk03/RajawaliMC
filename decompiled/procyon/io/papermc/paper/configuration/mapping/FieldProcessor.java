// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import java.lang.annotation.Annotation;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.AnnotatedType;

public interface FieldProcessor<V>
{
    V process(final AnnotatedType p0, final V p1, final V p2) throws SerializationException;
    
    public interface Factory<A extends Annotation, T>
    {
        FieldProcessor<T> make(final A p0, final AnnotatedType p1);
    }
}
