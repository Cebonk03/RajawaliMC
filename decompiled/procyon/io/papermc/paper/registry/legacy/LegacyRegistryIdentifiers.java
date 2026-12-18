// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.legacy;

import java.lang.reflect.Field;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.ParameterizedType;
import com.google.common.collect.ImmutableMap;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;

@Deprecated
public final class LegacyRegistryIdentifiers
{
    public static final Map<Class<?>, RegistryKey<?>> CLASS_TO_KEY_MAP;
    
    private LegacyRegistryIdentifiers() {
    }
    
    static {
        final ImmutableMap.Builder<Class<?>, RegistryKey<?>> builder = ImmutableMap.builder();
        try {
            for (final Field field : RegistryKey.class.getFields()) {
                if (field.getType() == RegistryKey.class) {
                    final Class<?> legacyType = GenericTypeReflector.erase(((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0]);
                    builder.put(legacyType, (RegistryKey)field.get(null));
                }
            }
        }
        catch (final ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
        CLASS_TO_KEY_MAP = builder.build();
    }
}
