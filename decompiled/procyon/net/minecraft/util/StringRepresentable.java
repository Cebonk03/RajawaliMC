// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import java.util.stream.Stream;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.List;
import java.util.Arrays;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import java.util.function.Supplier;

public interface StringRepresentable
{
    public static final int PRE_BUILT_MAP_THRESHOLD = 16;
    
    String getSerializedName();
    
    default <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnum(final Supplier<E[]> elementsSupplier) {
        return fromEnumWithMapping(elementsSupplier, string -> string);
    }
    
    default <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnumWithMapping(final Supplier<E[]> enumValues, final Function<String, String> keyFunction) {
        final E[] enums = enumValues.get();
        final Function<String, E> function = createNameLookup(enums, _enum -> keyFunction.apply(((StringRepresentable)_enum).getSerializedName()));
        return new EnumCodec<E>(enums, function);
    }
    
    default <T extends StringRepresentable> Codec<T> fromValues(final Supplier<T[]> valuesSupplier) {
        final T[] stringRepresentables = valuesSupplier.get();
        final Function<String, T> function = createNameLookup(stringRepresentables);
        final ToIntFunction<T> toIntFunction = Util.createIndexLookup((List<T>)Arrays.asList((T[])stringRepresentables));
        return new StringRepresentableCodec<T>(stringRepresentables, function, toIntFunction);
    }
    
    default <T extends StringRepresentable> Function<String, T> createNameLookup(final T[] values) {
        return createNameLookup(values, StringRepresentable::getSerializedName);
    }
    
    default <T> Function<String, T> createNameLookup(final T[] values, final Function<T, String> serializer) {
        if (values.length > 16) {
            final Map<String, T> obj;
            final Map<String, T> map = obj = Arrays.stream(values).collect(Collectors.toMap((Function<? super T, ? extends String>)serializer, object -> object));
            Objects.requireNonNull(obj);
            return (Function<String, T>)obj::get;
        }
        return (Function<String, T>)(string -> {
            final int length = values.length;
            int i = 0;
            while (i < length) {
                final Object object2 = values[i];
                if (serializer.apply(object2).equals(string)) {
                    return object2;
                }
                else {
                    ++i;
                }
            }
            return null;
        });
    }
    
    default Keyable keys(final StringRepresentable[] serializables) {
        return new Keyable() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                final Stream<Object> map = Arrays.stream(serializables).map((Function<? super StringRepresentable, ?>)StringRepresentable::getSerializedName);
                Objects.requireNonNull(ops);
                return (Stream<T>)map.map((Function<? super Object, ?>)ops::createString);
            }
        };
    }
    
    public static class EnumCodec<E extends Enum<E> & StringRepresentable> extends StringRepresentableCodec<E>
    {
        private final Function<String, E> resolver;
        
        public EnumCodec(final E[] values, final Function<String, E> resolver) {
            super(values, (Function<String, Enum<E> & StringRepresentable>)resolver, object -> object.ordinal());
            this.resolver = resolver;
        }
        
        public E byName(final String name) {
            return this.resolver.apply(name);
        }
        
        public E byName(final String name, final E defaultValue) {
            return Objects.requireNonNullElse(this.byName(name), defaultValue);
        }
        
        public E byName(final String name, final Supplier<? extends E> defaultValue) {
            return Objects.requireNonNullElseGet(this.byName(name), defaultValue);
        }
    }
    
    public static class StringRepresentableCodec<S extends StringRepresentable> implements Codec<S>
    {
        private final Codec<S> codec;
        
        public StringRepresentableCodec(final S[] values, final Function<String, S> nameLookup, final ToIntFunction<S> indexLookup) {
            this.codec = ExtraCodecs.orCompressed((Codec<S>)Codec.stringResolver(StringRepresentable::getSerializedName, (Function<String, E>)nameLookup), (Codec<S>)ExtraCodecs.idResolverCodec((ToIntFunction<E>)indexLookup, i -> (i >= 0 && i < values.length) ? values[i] : null, -1));
        }
        
        @Override
        public <T> DataResult<Pair<S, T>> decode(final DynamicOps<T> ops, final T value) {
            return this.codec.decode(ops, value);
        }
        
        @Override
        public <T> DataResult<T> encode(final S input, final DynamicOps<T> ops, final T prefix) {
            return this.codec.encode(input, ops, prefix);
        }
    }
}
