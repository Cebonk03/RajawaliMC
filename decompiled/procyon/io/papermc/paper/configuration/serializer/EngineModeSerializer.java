// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import io.papermc.paper.configuration.type.EngineMode;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public final class EngineModeSerializer extends ScalarSerializer<EngineMode>
{
    public EngineModeSerializer() {
        super((Class)EngineMode.class);
    }
    
    public EngineMode deserialize(final Type type, final Object obj) throws SerializationException {
        if (obj instanceof final Integer id) {
            try {
                return EngineMode.valueOf(id);
            }
            catch (final IllegalArgumentException e) {
                throw new SerializationException(id + " is not a valid id for type " + String.valueOf(type) + " for this node");
            }
        }
        throw new SerializationException(String.valueOf(obj) + " is not of a valid type " + String.valueOf(type) + " for this node");
    }
    
    protected Object serialize(final EngineMode item, final Predicate<Class<?>> typeSupported) {
        return item.getId();
    }
}
