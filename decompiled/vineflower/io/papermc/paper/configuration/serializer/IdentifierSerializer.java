package io.papermc.paper.configuration.serializer;

import java.lang.reflect.AnnotatedType;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public class IdentifierSerializer extends ScalarSerializer.Annotated<Identifier> {
   public static final ScalarSerializer<Identifier> INSTANCE = new IdentifierSerializer();

   private IdentifierSerializer() {
      super(Identifier.class);
   }

   public Identifier deserialize(AnnotatedType annotatedType, Object obj) throws SerializationException {
      return Identifier.read(obj.toString()).getOrThrow(s -> new SerializationException(Identifier.class, s));
   }

   protected Object serialize(AnnotatedType annotatedType, Identifier item, Predicate<Class<?>> typeSupported) {
      return item.toString();
   }
}
