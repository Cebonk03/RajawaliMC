/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer;

import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public class IdentifierSerializer
extends ScalarSerializer.Annotated<Identifier> {
    public static final ScalarSerializer<Identifier> INSTANCE = new IdentifierSerializer();
    private static transient /* synthetic */ String lJGDLnPGUH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IdentifierSerializer() {
        super(Identifier.class);
    }

    @Override
    public Identifier deserialize(AnnotatedType annotatedType, Object obj) throws SerializationException {
        return Identifier.read(obj.toString()).getOrThrow(s -> new SerializationException((Type)((Object)Identifier.class), (String)s));
    }

    @Override
    protected Object serialize(AnnotatedType annotatedType, Identifier item, Predicate<Class<?>> typeSupported) {
        return item.toString();
    }
}

