/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.mapping;

import com.google.common.base.Preconditions;
import io.papermc.paper.configuration.mapping.FieldProcessor;
import java.lang.reflect.AnnotatedType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.serialize.SerializationException;

public record DeserializedFieldInfo<V>(AnnotatedType fieldType, Object deserializedValue, @Nullable FieldProcessor<V> processor) {
    private static transient /* synthetic */ String gBBucPfIoY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public @Nullable V runProcessor(@Nullable Object valueInField, @Nullable Object deserializedValue) throws SerializationException {
        Preconditions.checkState(this.processor != null, "processor is null");
        return (V)this.processor.process(this.fieldType, deserializedValue, valueInField);
    }
}

