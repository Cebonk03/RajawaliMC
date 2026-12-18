/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer;

import io.papermc.paper.configuration.type.EngineMode;
import java.lang.reflect.Type;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public final class EngineModeSerializer
extends ScalarSerializer<EngineMode> {
    private static transient /* synthetic */ String mrMIzVvwbB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EngineModeSerializer() {
        super(EngineMode.class);
    }

    @Override
    public EngineMode deserialize(Type type, Object obj) throws SerializationException {
        if (obj instanceof Integer) {
            Integer id = (Integer)obj;
            try {
                return EngineMode.valueOf(id);
            }
            catch (IllegalArgumentException e) {
                throw new SerializationException(id + " is not a valid id for type " + String.valueOf(type) + " for this node");
            }
        }
        throw new SerializationException(String.valueOf(obj) + " is not of a valid type " + String.valueOf(type) + " for this node");
    }

    @Override
    protected Object serialize(EngineMode item, Predicate<Class<?>> typeSupported) {
        return item.getId();
    }
}

