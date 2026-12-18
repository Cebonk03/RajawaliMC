// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import org.spongepowered.configurate.serialize.SerializationException;
import com.google.common.base.Preconditions;
import java.lang.reflect.AnnotatedType;

record DeserializedFieldInfo<V>(AnnotatedType fieldType, Object deserializedValue, FieldProcessor<V> processor) {
    public V runProcessor(final Object valueInField, final Object deserializedValue) throws SerializationException {
        Preconditions.checkState(this.processor != null, (Object)"processor is null");
        return this.processor.process(this.fieldType, (V)deserializedValue, (V)valueInField);
    }
}
