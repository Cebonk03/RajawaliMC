/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.legacy;

import com.google.common.collect.ImmutableMap;
import io.leangen.geantyref.GenericTypeReflector;
import io.papermc.paper.registry.RegistryKey;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.Map;

@Deprecated
public final class LegacyRegistryIdentifiers {
    public static final Map<Class<?>, RegistryKey<?>> CLASS_TO_KEY_MAP;
    private static transient /* synthetic */ String FLIhCNKRCO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LegacyRegistryIdentifiers() {
    }

    static {
        ImmutableMap.Builder<Class<?>, RegistryKey> builder = ImmutableMap.builder();
        try {
            for (Field field : RegistryKey.class.getFields()) {
                if (field.getType() != RegistryKey.class) continue;
                Class<?> legacyType = GenericTypeReflector.erase(((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0]);
                builder.put(legacyType, (RegistryKey)field.get(null));
            }
        }
        catch (ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
        CLASS_TO_KEY_MAP = builder.build();
    }
}

