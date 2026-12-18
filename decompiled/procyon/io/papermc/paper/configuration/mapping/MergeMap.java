// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import org.spongepowered.configurate.serialize.SerializationException;
import java.util.Set;
import java.lang.annotation.Annotation;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import com.google.common.base.Preconditions;
import java.util.Collection;
import com.google.common.collect.Sets;
import java.lang.reflect.AnnotatedType;
import io.papermc.paper.configuration.serializer.collection.map.MapSerializer;
import com.mojang.logging.LogUtils;
import java.util.Map;
import org.slf4j.Logger;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.Documented;

@Documented
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface MergeMap {
    public static final Logger LOGGER = LogUtils.getClassLogger();
    public static final Definition<MergeMap, Map<?, ?>, Factory> DEFINITION = new Definition<MergeMap, Map<?, ?>, Factory>(MergeMap.class, MapSerializer.TYPE, new Factory());
    
    boolean restricted() default true;
    
    public static final class Factory implements FieldProcessor.Factory<MergeMap, Map<?, ?>>
    {
        @Override
        public FieldProcessor<Map<?, ?>> make(final MergeMap data, final AnnotatedType annotatedType) {
            return (FieldProcessor<Map<?, ?>>)((target, deserializedValue, valueInField) -> {
                if (valueInField != null && deserializedValue != null) {
                    if (data.restricted()) {
                        final ImmutableSet<Object> invalidKeys = Sets.difference(deserializedValue.keySet(), valueInField.keySet()).immutableCopy();
                        invalidKeys.iterator();
                        final Iterator iterator;
                        while (iterator.hasNext()) {
                            final Object invalidKey = iterator.next();
                            MergeMap.LOGGER.error("The key {} is not allowed to be added to the field {}", invalidKey, target);
                        }
                        deserializedValue.keySet().removeAll(invalidKeys);
                    }
                    valueInField.putAll(deserializedValue);
                    return valueInField;
                }
                else {
                    Preconditions.checkState(!data.restricted() || valueInField != null, (Object)"If marked as restricted, field must have a value");
                    return deserializedValue;
                }
            });
        }
    }
}
