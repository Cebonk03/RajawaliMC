/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public interface StringRepresentable {
    public static final int PRE_BUILT_MAP_THRESHOLD = 16;

    public String getSerializedName();

    public static <E extends Enum<E>> EnumCodec<E> fromEnum(Supplier<E[]> elementsSupplier) {
        return StringRepresentable.fromEnumWithMapping(elementsSupplier, string -> string);
    }

    public static <E extends Enum<E>> EnumCodec<E> fromEnumWithMapping(Supplier<E[]> enumValues, Function<String, String> keyFunction) {
        Enum[] enums = (Enum[])enumValues.get();
        Function<String, Enum> function = StringRepresentable.createNameLookup(enums, _enum -> (String)keyFunction.apply(((StringRepresentable)((Object)_enum)).getSerializedName()));
        return new EnumCodec(enums, function);
    }

    public static <T extends StringRepresentable> Codec<T> fromValues(Supplier<T[]> valuesSupplier) {
        StringRepresentable[] stringRepresentables = (StringRepresentable[])valuesSupplier.get();
        Function function = StringRepresentable.createNameLookup((StringRepresentable[])stringRepresentables);
        ToIntFunction<StringRepresentable> toIntFunction = Util.createIndexLookup(Arrays.asList(stringRepresentables));
        return new StringRepresentableCodec(stringRepresentables, function, toIntFunction);
    }

    public static <T extends StringRepresentable> Function<String, @Nullable T> createNameLookup(T[] values) {
        return StringRepresentable.createNameLookup(values, StringRepresentable::getSerializedName);
    }

    public static <T> Function<String, @Nullable T> createNameLookup(T[] values, Function<T, String> serializer) {
        if (values.length > 16) {
            Map<String, Object> map = Arrays.stream(values).collect(Collectors.toMap(serializer, object -> object));
            return map::get;
        }
        return string -> {
            for (Object object : values) {
                if (!((String)serializer.apply(object)).equals(string)) continue;
                return object;
            }
            return null;
        };
    }

    public static Keyable keys(final StringRepresentable[] serializables) {
        return new Keyable(){
            private static transient /* synthetic */ String EQdmdRDWkL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Arrays.stream(serializables).map(StringRepresentable::getSerializedName).map(ops::createString);
            }
        };
    }

    public static class EnumCodec<E extends Enum<E>>
    extends StringRepresentableCodec<E> {
        private final Function<String, @Nullable E> resolver;
        private static transient /* synthetic */ String bvsyRydQli = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public EnumCodec(E[] values, Function<String, E> resolver) {
            super(values, resolver, object -> object.ordinal());
            this.resolver = resolver;
        }

        public @Nullable E byName(String name) {
            return (E)((Enum)this.resolver.apply(name));
        }

        public E byName(String name, E defaultValue) {
            return (E)((Enum)Objects.requireNonNullElse(this.byName(name), defaultValue));
        }

        public E byName(String name, Supplier<? extends E> defaultValue) {
            return (E)((Enum)Objects.requireNonNullElseGet(this.byName(name), defaultValue));
        }
    }

    public static class StringRepresentableCodec<S extends StringRepresentable>
    implements Codec<S> {
        private final Codec<S> codec;
        private static transient /* synthetic */ String vDNpqAnAJj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public StringRepresentableCodec(S[] values, Function<String, @Nullable S> nameLookup, ToIntFunction<S> indexLookup) {
            this.codec = ExtraCodecs.orCompressed(Codec.stringResolver(StringRepresentable::getSerializedName, nameLookup), ExtraCodecs.idResolverCodec(indexLookup, i -> i >= 0 && i < values.length ? values[i] : null, -1));
        }

        @Override
        public <T> DataResult<Pair<S, T>> decode(DynamicOps<T> ops, T value) {
            return this.codec.decode(ops, value);
        }

        @Override
        public <T> DataResult<T> encode(S input, DynamicOps<T> ops, T prefix) {
            return this.codec.encode(input, ops, prefix);
        }
    }
}

