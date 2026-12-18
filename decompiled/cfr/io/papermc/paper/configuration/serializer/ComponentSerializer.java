/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer;

import java.lang.reflect.AnnotatedType;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public class ComponentSerializer
extends ScalarSerializer.Annotated<Component> {
    private static transient /* synthetic */ String PhxbhBqToU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ComponentSerializer() {
        super(Component.class);
    }

    @Override
    public Component deserialize(AnnotatedType type, Object obj) throws SerializationException {
        return MiniMessage.miniMessage().deserialize(obj.toString());
    }

    @Override
    protected Object serialize(AnnotatedType type, Component item, Predicate<Class<?>> typeSupported) {
        return MiniMessage.miniMessage().serialize(item);
    }
}

