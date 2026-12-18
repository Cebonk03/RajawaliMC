// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.util.Collections;
import net.minecraft.world.entity.MobCategory;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.function.Function;
import java.lang.reflect.Type;
import java.util.Map;
import net.minecraft.util.StringRepresentable;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public final class StringRepresentableSerializer extends ScalarSerializer<StringRepresentable>
{
    private static final Map<Type, Function<String, StringRepresentable>> TYPES;
    
    public StringRepresentableSerializer() {
        super((Class)StringRepresentable.class);
    }
    
    public static boolean isValidFor(final Type type) {
        return StringRepresentableSerializer.TYPES.containsKey(type);
    }
    
    private static <E extends Enum<E> & StringRepresentable> Map.Entry<Type, Function<String, StringRepresentable>> createEntry(final Class<E> type) {
        return (Map.Entry<Type, Function<String, StringRepresentable>>)Map.entry(type, s -> {
            final Enum[] array = type.getEnumConstants();
            final int length = array.length;
            int i = 0;
            while (i < length) {
                final Enum value = array[i];
                if (((StringRepresentable)value).getSerializedName().equals(s)) {
                    return (StringRepresentable)value;
                }
                else {
                    ++i;
                }
            }
            return null;
        });
    }
    
    public StringRepresentable deserialize(final Type type, final Object obj) throws SerializationException {
        final Function<String, StringRepresentable> function = StringRepresentableSerializer.TYPES.get(type);
        if (function == null) {
            throw new SerializationException(String.valueOf(type) + " isn't registered");
        }
        return function.apply(obj.toString());
    }
    
    protected Object serialize(final StringRepresentable item, final Predicate<Class<?>> typeSupported) {
        return item.getSerializedName();
    }
    
    static {
        TYPES = Collections.synchronizedMap(Map.ofEntries(createEntry(MobCategory.class)));
    }
}
