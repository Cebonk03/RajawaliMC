// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.List;
import java.util.function.Function;
import java.util.Arrays;
import org.spongepowered.configurate.util.EnumLookup;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.AnnotatedType;
import io.leangen.geantyref.TypeToken;
import org.slf4j.Logger;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public class EnumValueSerializer extends ScalarSerializer.Annotated<Enum<?>>
{
    private static final Logger LOGGER;
    
    public EnumValueSerializer() {
        super((TypeToken)new TypeToken<Enum<?>>() {});
    }
    
    public Enum<?> deserialize(final AnnotatedType annotatedType, final Object obj) throws SerializationException {
        final String enumConstant = obj.toString();
        final Class<? extends Enum> typeClass = GenericTypeReflector.erase(annotatedType.getType()).asSubclass(Enum.class);
        Enum<?> ret = EnumLookup.lookupEnum((Class)typeClass, enumConstant);
        if (ret == null) {
            ret = EnumLookup.lookupEnum((Class)typeClass, enumConstant.replace("-", "_"));
        }
        if (ret == null) {
            final boolean longer = ((Enum[])typeClass.getEnumConstants()).length > 10;
            final List<String> options = Arrays.stream((Enum[])typeClass.getEnumConstants()).limit(10L).map((Function<? super Enum, ? extends String>)Enum::name).toList();
            EnumValueSerializer.LOGGER.error("Invalid enum constant provided, expected one of [{}{}], but got {}", String.join(", ", options), longer ? ", ..." : "", enumConstant);
        }
        return ret;
    }
    
    public Object serialize(final AnnotatedType type, final Enum<?> item, final Predicate<Class<?>> typeSupported) {
        return item.name();
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
