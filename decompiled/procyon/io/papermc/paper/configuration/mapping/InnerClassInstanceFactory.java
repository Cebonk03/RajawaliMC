// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import java.util.Objects;
import io.leangen.geantyref.GenericTypeReflector;
import java.util.function.Supplier;
import java.util.Iterator;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.LinkedHashMap;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.Map;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer;

final class InnerClassInstanceFactory implements FieldDiscoverer.MutableInstanceFactory<Map<Field, DeserializedFieldInfo<?>>>
{
    private final InnerClassInstanceSupplier instanceSupplier;
    private final AnnotatedType targetType;
    
    InnerClassInstanceFactory(final InnerClassInstanceSupplier instanceSupplier, final AnnotatedType targetType) {
        this.instanceSupplier = instanceSupplier;
        this.targetType = targetType;
    }
    
    public Map<Field, DeserializedFieldInfo<?>> begin() {
        return new LinkedHashMap<Field, DeserializedFieldInfo<?>>();
    }
    
    public void complete(final Object instance, final Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
        boolean hasProcessor;
        Object valueInField;
        Object deserializedValue;
        InnerClassFieldDiscoverer.ImplicitProvider implicitProvider;
        Supplier<Object> provider;
        Object newFieldValue;
        Label_0229_Outer:Label_0213_Outer:
        for (Map.Entry<Field, DeserializedFieldInfo<?>> entry : intermediate.entrySet()) {
            hasProcessor = (entry.getValue().processor() != null);
            try {
                valueInField = entry.getKey().get(instance);
                deserializedValue = entry.getValue().deserializedValue();
                Label_0174: {
                    if (!(deserializedValue instanceof InnerClassFieldDiscoverer.ImplicitProvider)) {
                        break Label_0174;
                    }
                    implicitProvider = (InnerClassFieldDiscoverer.ImplicitProvider)deserializedValue;
                    try {
                        provider = implicitProvider.provider();
                        newFieldValue = provider.get();
                        if (hasProcessor) {
                            newFieldValue = entry.getValue().runProcessor(valueInField, newFieldValue);
                        }
                        if (newFieldValue == null || valueInField != null) {
                            continue Label_0229_Outer;
                        }
                        entry.getKey().set(instance, newFieldValue);
                        while (true) {
                            while (true) {
                                continue Label_0229_Outer;
                                entry.getKey().set(instance, newFieldValue);
                                continue Label_0213_Outer;
                            }
                            newFieldValue = entry.getValue().deserializedValue();
                            iftrue(Label_0213:)(!hasProcessor);
                            newFieldValue = entry.getValue().runProcessor(valueInField, newFieldValue);
                            continue;
                        }
                    }
                    catch (final Throwable cause) {
                        throw new MatchException(cause.toString(), cause);
                    }
                }
            }
            catch (final IllegalAccessException e) {
                throw new SerializationException(this.targetType.getType(), (Throwable)e);
            }
            catch (final SerializationException ex) {
                ex.initType(entry.getValue().fieldType());
            }
        }
    }
    
    public Object complete(final Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
        final Object targetInstance = Objects.requireNonNull(this.instanceSupplier.instanceMap().get(GenericTypeReflector.erase(this.targetType.getType())), () -> String.valueOf(this.targetType.getType()) + " must already have an instance created");
        this.complete(targetInstance, intermediate);
        return targetInstance;
    }
    
    public boolean canCreateInstances() {
        return true;
    }
}
