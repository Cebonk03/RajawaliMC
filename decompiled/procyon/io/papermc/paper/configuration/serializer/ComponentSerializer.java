// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import net.kyori.adventure.text.minimessage.MiniMessage;
import java.lang.reflect.AnnotatedType;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public class ComponentSerializer extends ScalarSerializer.Annotated<Component>
{
    public ComponentSerializer() {
        super((Class)Component.class);
    }
    
    public Component deserialize(final AnnotatedType type, final Object obj) throws SerializationException {
        return ((net.kyori.adventure.text.serializer.ComponentSerializer<I, Component, String>)MiniMessage.miniMessage()).deserialize(obj.toString());
    }
    
    protected Object serialize(final AnnotatedType type, final Component item, final Predicate<Class<?>> typeSupported) {
        return ((net.kyori.adventure.text.serializer.ComponentSerializer<Component, O, Object>)MiniMessage.miniMessage()).serialize(item);
    }
}
