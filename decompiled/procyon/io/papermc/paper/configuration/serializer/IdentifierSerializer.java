// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.util.function.Predicate;
import java.lang.reflect.Type;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.AnnotatedType;
import net.minecraft.resources.Identifier;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public class IdentifierSerializer extends ScalarSerializer.Annotated<Identifier>
{
    public static final ScalarSerializer<Identifier> INSTANCE;
    
    private IdentifierSerializer() {
        super((Class)Identifier.class);
    }
    
    public Identifier deserialize(final AnnotatedType annotatedType, final Object obj) throws SerializationException {
        return Identifier.read(obj.toString()).getOrThrow(s -> new SerializationException((Type)Identifier.class, s));
    }
    
    protected Object serialize(final AnnotatedType annotatedType, final Identifier item, final Predicate<Class<?>> typeSupported) {
        return item.toString();
    }
    
    static {
        INSTANCE = (ScalarSerializer)new IdentifierSerializer();
    }
}
