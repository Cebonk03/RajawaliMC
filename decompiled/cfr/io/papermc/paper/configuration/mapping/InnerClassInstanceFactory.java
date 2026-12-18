/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.mapping;

import io.leangen.geantyref.GenericTypeReflector;
import io.papermc.paper.configuration.mapping.DeserializedFieldInfo;
import io.papermc.paper.configuration.mapping.InnerClassFieldDiscoverer;
import io.papermc.paper.configuration.mapping.InnerClassInstanceSupplier;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer;
import org.spongepowered.configurate.serialize.SerializationException;

final class InnerClassInstanceFactory
implements FieldDiscoverer.MutableInstanceFactory<Map<Field, DeserializedFieldInfo<?>>> {
    private final InnerClassInstanceSupplier instanceSupplier;
    private final AnnotatedType targetType;
    private static transient /* synthetic */ String xcLTpRtTRX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    InnerClassInstanceFactory(InnerClassInstanceSupplier instanceSupplier, AnnotatedType targetType) {
        this.instanceSupplier = instanceSupplier;
        this.targetType = targetType;
    }

    @Override
    public Map<Field, DeserializedFieldInfo<?>> begin() {
        return new LinkedHashMap();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void complete(Object instance, Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
        Iterator<Map.Entry<Field, DeserializedFieldInfo<?>>> iterator = intermediate.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Field, DeserializedFieldInfo<?>> entry = iterator.next();
            boolean hasProcessor = entry.getValue().processor() != null;
            try {
                Object newFieldValue;
                Object valueInField23322 = entry.getKey().get(instance);
                Object object = entry.getValue().deserializedValue();
                if (object instanceof InnerClassFieldDiscoverer.ImplicitProvider) {
                    block9: {
                        InnerClassFieldDiscoverer.ImplicitProvider implicitProvider = (InnerClassFieldDiscoverer.ImplicitProvider)object;
                        try {
                            Supplier<Object> supplier;
                            Supplier<Object> provider = supplier = implicitProvider.provider();
                            newFieldValue = provider.get();
                            if (!hasProcessor) break block9;
                        }
                        catch (Throwable valueInField23322) {
                            throw new MatchException(valueInField23322.toString(), valueInField23322);
                        }
                        newFieldValue = entry.getValue().runProcessor(valueInField23322, newFieldValue);
                    }
                    if (newFieldValue == null || valueInField23322 != null) continue;
                    entry.getKey().set(instance, newFieldValue);
                    continue;
                }
                newFieldValue = entry.getValue().deserializedValue();
                if (hasProcessor) {
                    newFieldValue = entry.getValue().runProcessor(valueInField23322, newFieldValue);
                }
                entry.getKey().set(instance, newFieldValue);
                continue;
            }
            catch (IllegalAccessException e) {
                throw new SerializationException(this.targetType.getType(), (Throwable)e);
            }
            catch (SerializationException ex) {
                ex.initType(entry.getValue().fieldType());
                continue;
            }
            break;
        }
        return;
    }

    @Override
    public Object complete(Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
        Object targetInstance = Objects.requireNonNull(this.instanceSupplier.instanceMap().get(GenericTypeReflector.erase(this.targetType.getType())), () -> String.valueOf(this.targetType.getType()) + " must already have an instance created");
        this.complete(targetInstance, intermediate);
        return targetInstance;
    }

    @Override
    public boolean canCreateInstances() {
        return true;
    }
}

