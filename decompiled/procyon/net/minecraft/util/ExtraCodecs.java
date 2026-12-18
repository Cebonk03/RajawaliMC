// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.common.collect.ForwardingMultimap;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.codecs.BaseMapCodec;
import java.util.Collections;
import java.util.Set;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.BiMap;
import net.minecraft.core.UUIDUtil;
import com.google.common.primitives.UnsignedBytes;
import net.minecraft.nbt.NbtOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import org.joml.Vector2f;
import org.joml.Vector3i;
import org.joml.Vector4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.util.regex.PatternSyntaxException;
import java.util.Base64;
import org.apache.commons.lang3.StringEscapeUtils;
import java.util.Arrays;
import java.util.stream.LongStream;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.resources.Identifier;
import java.net.URISyntaxException;
import java.util.function.Supplier;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import com.mojang.datafixers.util.Function3;
import java.util.UUID;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.time.temporal.TemporalAccessor;
import java.time.format.DateTimeFormatter;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Decoder;
import java.util.Iterator;
import java.util.Collection;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.Lifecycle;
import java.util.stream.Stream;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.function.Consumer;
import org.apache.commons.lang3.mutable.MutableObject;
import com.mojang.datafixers.util.Either;
import java.util.Objects;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.HexFormat;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.net.URI;
import com.mojang.serialization.MapCodec;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.properties.Property;
import java.util.BitSet;
import java.util.OptionalLong;
import java.util.Optional;
import java.util.function.Function;
import java.time.Instant;
import java.util.regex.Pattern;
import org.joml.Matrix4fc;
import org.joml.AxisAngle4f;
import org.joml.Quaternionfc;
import org.joml.Vector4fc;
import org.joml.Vector3ic;
import org.joml.Vector3fc;
import org.joml.Vector2fc;
import net.minecraft.nbt.Tag;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;

public class ExtraCodecs
{
    public static final Codec<JsonElement> JSON;
    public static final Codec<Object> JAVA;
    public static final Codec<Tag> NBT;
    public static final Codec<Vector2fc> VECTOR2F;
    public static final Codec<Vector3fc> VECTOR3F;
    public static final Codec<Vector3ic> VECTOR3I;
    public static final Codec<Vector4fc> VECTOR4F;
    public static final Codec<Quaternionfc> QUATERNIONF_COMPONENTS;
    public static final Codec<AxisAngle4f> AXISANGLE4F;
    public static final Codec<Quaternionfc> QUATERNIONF;
    public static final Codec<Matrix4fc> MATRIX4F;
    private static final String HEX_COLOR_PREFIX = "#";
    public static final Codec<Integer> RGB_COLOR_CODEC;
    public static final Codec<Integer> ARGB_COLOR_CODEC;
    public static final Codec<Integer> STRING_RGB_COLOR;
    public static final Codec<Integer> STRING_ARGB_COLOR;
    public static final Codec<Integer> UNSIGNED_BYTE;
    public static final Codec<Integer> NON_NEGATIVE_INT;
    public static final Codec<Integer> POSITIVE_INT;
    public static final Codec<Long> NON_NEGATIVE_LONG;
    public static final Codec<Long> POSITIVE_LONG;
    public static final Codec<Float> NON_NEGATIVE_FLOAT;
    public static final Codec<Float> POSITIVE_FLOAT;
    public static final Codec<Pattern> PATTERN;
    public static final Codec<Instant> INSTANT_ISO8601;
    public static final Codec<byte[]> BASE64_STRING;
    public static final Codec<String> ESCAPED_STRING;
    public static final Codec<TagOrElementLocation> TAG_OR_ELEMENT_ID;
    public static final Function<Optional<Long>, OptionalLong> toOptionalLong;
    public static final Function<OptionalLong, Optional<Long>> fromOptionalLong;
    public static final Codec<BitSet> BIT_SET;
    public static final int MAX_PROPERTY_NAME_LENGTH = 64;
    public static final int MAX_PROPERTY_VALUE_LENGTH = 32767;
    public static final int MAX_PROPERTY_SIGNATURE_LENGTH = 1024;
    public static final int MAX_PROPERTIES = 16;
    private static final Codec<Property> PROPERTY;
    public static final Codec<PropertyMap> PROPERTY_MAP;
    public static final Codec<String> PLAYER_NAME;
    public static final Codec<GameProfile> AUTHLIB_GAME_PROFILE;
    public static final MapCodec<GameProfile> STORED_GAME_PROFILE;
    public static final Codec<String> NON_EMPTY_STRING;
    public static final Codec<Integer> CODEPOINT;
    public static final Codec<String> RESOURCE_PATH_CODEC;
    public static final Codec<URI> UNTRUSTED_URI;
    public static final Codec<String> CHAT_STRING;
    
    public static <T> Codec<T> converter(final DynamicOps<T> ops) {
        return Codec.PASSTHROUGH.xmap(data -> data.convert(ops).getValue(), value -> new Dynamic(ops, value));
    }
    
    private static Codec<Integer> hexColor(final int digits) {
        final long l = (1L << digits * 4) - 1L;
        return Codec.STRING.comapFlatMap(string -> {
            if (!string.startsWith("#")) {
                return DataResult.error(() -> "Hex color must begin with #");
            }
            else {
                final int i = string.length() - "#".length();
                if (i != digits) {
                    return DataResult.error(() -> "Hex color is wrong size, expected " + digits + " digits but got " + i);
                }
                else {
                    try {
                        final long l2 = HexFormat.fromHexDigitsToLong(string, "#".length(), string.length());
                        return (DataResult<Object>)((l2 >= 0L && l2 <= l) ? DataResult.success((int)l2) : DataResult.error(() -> "Color value out of range: " + string));
                    }
                    catch (final NumberFormatException var7) {
                        return DataResult.error(() -> "Invalid color value: " + string);
                    }
                }
            }
        }, integer -> "#" + HexFormat.of().toHexDigits(integer, digits));
    }
    
    public static <P, I> Codec<I> intervalCodec(final Codec<P> codec, final String minFieldName, final String maxFieldName, final BiFunction<P, P, DataResult<I>> factory, final Function<I, P> minGetter, final Function<I, P> maxGetter) {
        final Codec<I> codec2 = Codec.list(codec).comapFlatMap(list -> Util.fixedSize((List<Object>)list, 2).flatMap(list1 -> {
            final Object object = list1.get(0);
            final Object object2 = list1.get(1);
            return (DataResult<?>)factory.apply(object, object2);
        }), object -> ImmutableList.of(minGetter.apply(object), maxGetter.apply(object)));
        final Codec<I> codec3 = RecordCodecBuilder.create(instance -> instance.group(codec.fieldOf(minFieldName).forGetter(Pair::getFirst), codec.fieldOf(maxFieldName).forGetter(Pair::getSecond)).apply(instance, Pair::of)).comapFlatMap(pair -> factory.apply(pair.getFirst(), pair.getSecond()), object -> Pair.of(minGetter.apply(object), maxGetter.apply(object)));
        final Codec<I> codec4 = Codec.withAlternative(codec2, (Codec<? extends I>)codec3);
        return Codec.either(codec, codec4).comapFlatMap(either -> either.map(object -> factory.apply(object, object), DataResult::success), object -> {
            final Object object3 = minGetter.apply(object);
            final Object object4 = maxGetter.apply(object);
            return Objects.equals(object3, object4) ? Either.left(object3) : Either.right(object);
        });
    }
    
    public static <A> Codec.ResultFunction<A> orElsePartial(final A value) {
        return new Codec.ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(final DynamicOps<T> ops, final T input, final DataResult<Pair<A, T>> a) {
                final MutableObject obj;
                final MutableObject<String> mutableObject = obj = new MutableObject();
                Objects.requireNonNull(obj);
                final Optional<Pair<A, T>> optional = a.resultOrPartial((Consumer<String>)obj::setValue);
                return optional.isPresent() ? a : DataResult.error(() -> "(" + (String)mutableObject.get() + " -> using default)", Pair.of(value, input));
            }
            
            @Override
            public <T> DataResult<T> coApply(final DynamicOps<T> ops, final A input, final DataResult<T> t) {
                return t;
            }
            
            @Override
            public String toString() {
                return "OrElsePartial[" + String.valueOf(value);
            }
        };
    }
    
    public static <E> Codec<E> idResolverCodec(final ToIntFunction<E> encoder, final IntFunction<E> decoder, final int notFoundValue) {
        return Codec.INT.flatXmap(integer -> Optional.ofNullable(decoder.apply(integer)).map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown element id: " + integer)), object -> {
            final int i = encoder.applyAsInt(object);
            return (i == notFoundValue) ? DataResult.error(() -> "Element with unknown id: " + String.valueOf(object)) : DataResult.success(i);
        });
    }
    
    public static <I, E> Codec<E> idResolverCodec(final Codec<I> idCodec, final Function<I, E> idToValue, final Function<E, I> valueToId) {
        return idCodec.flatXmap(object -> {
            final Object object2 = idToValue.apply(object);
            return (object2 == null) ? DataResult.error(() -> "Unknown element id: " + String.valueOf(object)) : DataResult.success(object2);
        }, object -> {
            final Object object3 = valueToId.apply(object);
            return (object3 == null) ? DataResult.error(() -> "Element with unknown id: " + String.valueOf(object)) : DataResult.success(object3);
        });
    }
    
    public static <E> Codec<E> orCompressed(final Codec<E> first, final Codec<E> second) {
        return new Codec<E>() {
            @Override
            public <T> DataResult<T> encode(final E input, final DynamicOps<T> ops, final T prefix) {
                return ops.compressMaps() ? second.encode(input, ops, prefix) : first.encode(input, ops, prefix);
            }
            
            @Override
            public <T> DataResult<Pair<E, T>> decode(final DynamicOps<T> ops, final T input) {
                return ops.compressMaps() ? second.decode(ops, input) : first.decode(ops, input);
            }
            
            @Override
            public String toString() {
                return String.valueOf(first) + " orCompressed " + String.valueOf(second);
            }
        };
    }
    
    public static <E> MapCodec<E> orCompressed(final MapCodec<E> first, final MapCodec<E> second) {
        return new MapCodec<E>() {
            @Override
            public <T> RecordBuilder<T> encode(final E input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return ops.compressMaps() ? second.encode(input, ops, prefix) : first.encode(input, ops, prefix);
            }
            
            @Override
            public <T> DataResult<E> decode(final DynamicOps<T> ops, final MapLike<T> prefix) {
                return ops.compressMaps() ? second.decode(ops, prefix) : first.decode(ops, prefix);
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return second.keys(ops);
            }
            
            @Override
            public String toString() {
                return String.valueOf(first) + " orCompressed " + String.valueOf(second);
            }
        };
    }
    
    public static <E> Codec<E> overrideLifecycle(final Codec<E> codec, final Function<E, Lifecycle> applyLifecycle, final Function<E, Lifecycle> coApplyLifecycle) {
        return codec.mapResult(new Codec.ResultFunction<E>() {
            @Override
            public <T> DataResult<Pair<E, T>> apply(final DynamicOps<T> dynamicOps, final T object, final DataResult<Pair<E, T>> dataResult) {
                return dataResult.result().map(pair -> {
                    final Object val$applyLifecycle = applyLifecycle;
                    return dataResult.setLifecycle(applyLifecycle.apply(pair.getFirst()));
                }).orElse(dataResult);
            }
            
            @Override
            public <T> DataResult<T> coApply(final DynamicOps<T> dynamicOps, final E object, final DataResult<T> dataResult) {
                return dataResult.setLifecycle(coApplyLifecycle.apply(object));
            }
            
            @Override
            public String toString() {
                return "WithLifecycle[" + String.valueOf(applyLifecycle) + " " + String.valueOf(coApplyLifecycle);
            }
        });
    }
    
    public static <E> Codec<E> overrideLifecycle(final Codec<E> codec, final Function<E, Lifecycle> lifecycleGetter) {
        return overrideLifecycle(codec, lifecycleGetter, lifecycleGetter);
    }
    
    public static <K, V> StrictUnboundedMapCodec<K, V> strictUnboundedMap(final Codec<K> key, final Codec<V> value) {
        return new StrictUnboundedMapCodec<K, V>(key, value);
    }
    
    public static <E> Codec<List<E>> compactListCodec(final Codec<E> elementCodec) {
        return compactListCodec(elementCodec, elementCodec.listOf());
    }
    
    public static <E> Codec<List<E>> compactListCodec(final Codec<E> elementCodec, final Codec<List<E>> listCodec) {
        return Codec.either(listCodec, elementCodec).xmap(either -> either.map(list -> list, List::of), list -> (list.size() == 1) ? Either.right(list.getFirst()) : Either.left(list));
    }
    
    private static Codec<Integer> intRangeWithMessage(final int min, final int max, final Function<Integer, String> errorMessage) {
        return Codec.INT.validate(integer -> (integer.compareTo(min) >= 0 && integer.compareTo(max) <= 0) ? DataResult.success(integer) : DataResult.error(() -> errorMessage.apply(integer)));
    }
    
    public static Codec<Integer> intRange(final int min, final int max) {
        return intRangeWithMessage(min, max, integer -> "Value must be within range [" + min + ";" + max + "]: " + integer);
    }
    
    private static Codec<Long> longRangeWithMessage(final long min, final long max, final Function<Long, String> errorMessage) {
        return Codec.LONG.validate(_long -> (_long.compareTo(min) >= 0L && _long.compareTo(max) <= 0L) ? DataResult.success(_long) : DataResult.error(() -> errorMessage.apply(_long)));
    }
    
    public static Codec<Long> longRange(final int min, final int max) {
        return longRangeWithMessage((long)min, (long)max, _long -> "Value must be within range [" + min + ";" + max + "]: " + _long);
    }
    
    private static Codec<Float> floatRangeMinInclusiveWithMessage(final float min, final float max, final Function<Float, String> errorMessage) {
        return Codec.FLOAT.validate(_float -> (_float.compareTo(min) >= 0 && _float.compareTo(max) <= 0) ? DataResult.success(_float) : DataResult.error(() -> errorMessage.apply(_float)));
    }
    
    private static Codec<Float> floatRangeMinExclusiveWithMessage(final float min, final float max, final Function<Float, String> errorMessage) {
        return Codec.FLOAT.validate(_float -> (_float.compareTo(min) > 0 && _float.compareTo(max) <= 0) ? DataResult.success(_float) : DataResult.error(() -> errorMessage.apply(_float)));
    }
    
    public static Codec<Float> floatRange(final float min, final float max) {
        return floatRangeMinInclusiveWithMessage(min, max, _float -> "Value must be within range [" + min + ";" + max + "]: " + _float);
    }
    
    public static <T> Codec<List<T>> nonEmptyList(final Codec<List<T>> codec) {
        return codec.validate(list -> list.isEmpty() ? DataResult.error(() -> "List must have contents") : DataResult.success(list));
    }
    
    public static <T> Codec<HolderSet<T>> nonEmptyHolderSet(final Codec<HolderSet<T>> codec) {
        return codec.validate(holderSet -> holderSet.unwrap().right().filter(List::isEmpty).isPresent() ? DataResult.error(() -> "List must have contents") : DataResult.success(holderSet));
    }
    
    public static <M extends Map<?, ?>> Codec<M> nonEmptyMap(final Codec<M> mapCodec) {
        return mapCodec.validate(map -> map.isEmpty() ? DataResult.error(() -> "Map must have contents") : DataResult.success(map));
    }
    
    public static <E> MapCodec<E> retrieveContext(final Function<DynamicOps<?>, DataResult<E>> retriever) {
        class ContextRetrievalCodec extends MapCodec<E>
        {
            @Override
            public <T> RecordBuilder<T> encode(final E input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                return prefix;
            }
            
            @Override
            public <T> DataResult<E> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                return retriever.apply(ops);
            }
            
            @Override
            public String toString() {
                return "ContextRetrievalCodec[" + String.valueOf(retriever);
            }
            
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.empty();
            }
        }
        return new ContextRetrievalCodec();
    }
    
    public static <E, L extends Collection<E>, T> Function<L, DataResult<L>> ensureHomogenous(final Function<E, T> typeGetter) {
        return (Function<L, DataResult<L>>)(collection -> {
            final Iterator<Object> iterator = collection.iterator();
            if (iterator.hasNext()) {
                final T object = typeGetter.apply(iterator.next());
                while (iterator.hasNext()) {
                    final Object object2 = iterator.next();
                    final T object3 = typeGetter.apply(object2);
                    if (object3 != object) {
                        return DataResult.error(() -> "Mixed type list: element " + String.valueOf(object1) + " had type " + String.valueOf(object2) + ", but list is of type " + String.valueOf(object));
                    }
                }
            }
            return (DataResult<Object>)DataResult.success(collection, Lifecycle.stable());
        });
    }
    
    public static <A> Codec<A> catchDecoderException(final Codec<A> codec) {
        return Codec.of(codec, new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T value) {
                try {
                    return codec.decode(ops, value);
                }
                catch (final Exception var4) {
                    return DataResult.error(() -> "Caught exception decoding " + String.valueOf(value) + ": " + var4.getMessage());
                }
            }
        });
    }
    
    public static Codec<TemporalAccessor> temporalCodec(final DateTimeFormatter dateTimeFormatter) {
        final PrimitiveCodec<String> string = Codec.STRING;
        final Function<Object, DataResult<TemporalAccessor>> to = string -> {
            try {
                return DataResult.success(dateTimeFormatter.parse(string));
            }
            catch (final Exception var3) {
                final Exception obj;
                Objects.requireNonNull(obj);
                return DataResult.error(obj::getMessage);
            }
        };
        Objects.requireNonNull(dateTimeFormatter);
        return (Codec<TemporalAccessor>)string.comapFlatMap((Function<? super Object, ? extends DataResult<?>>)to, (Function<? super Object, ?>)dateTimeFormatter::format);
    }
    
    public static MapCodec<OptionalLong> asOptionalLong(final MapCodec<Optional<Long>> codec) {
        return codec.xmap((Function<? super Optional<Long>, ? extends OptionalLong>)ExtraCodecs.toOptionalLong, (Function<? super OptionalLong, ? extends Optional<Long>>)ExtraCodecs.fromOptionalLong);
    }
    
    private static MapCodec<GameProfile> gameProfileCodec(final Codec<UUID> idCodec) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(idCodec.fieldOf("id").forGetter(GameProfile::id), ExtraCodecs.PLAYER_NAME.fieldOf("name").forGetter(GameProfile::name), ExtraCodecs.PROPERTY_MAP.optionalFieldOf("properties", PropertyMap.EMPTY).forGetter(GameProfile::properties)).apply(instance, GameProfile::new));
    }
    
    public static <K, V> Codec<Map<K, V>> sizeLimitedMap(final Codec<Map<K, V>> mapCodec, final int maxSize) {
        return mapCodec.validate(map -> (map.size() > maxSize) ? DataResult.error(() -> "Map is too long: " + map.size() + ", expected range [0-" + maxSize) : DataResult.success(map));
    }
    
    public static <T> Codec<Object2BooleanMap<T>> object2BooleanMap(final Codec<T> codec) {
        return Codec.unboundedMap(codec, Codec.BOOL).xmap((Function<? super Object, ? extends Object2BooleanMap<T>>)Object2BooleanOpenHashMap::new, (Function<? super Object2BooleanMap<T>, ?>)Object2ObjectOpenHashMap::new);
    }
    
    @Deprecated
    public static <K, V> MapCodec<V> dispatchOptionalValue(final String key1, final String key2, final Codec<K> codec, final Function<? super V, ? extends K> keyGetter, final Function<? super K, ? extends Codec<? extends V>> codecGetter) {
        return new MapCodec<V>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return Stream.of((T[])new Object[] { ops.createString(key1), ops.createString(key2) });
            }
            
            @Override
            public <T> DataResult<V> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                final T object = input.get(key1);
                return (object == null) ? DataResult.error(() -> {
                    final Object val$key1 = key1;
                    return "Missing \"" + key1 + "\" in: " + String.valueOf(input);
                }) : codec.decode(ops, object).flatMap(pair -> {
                    final Object val$key2 = key2;
                    final Object val$codecGetter = codecGetter;
                    input.get(key2);
                    Objects.requireNonNull(ops);
                    final Object obj;
                    final T object2 = Objects.requireNonNullElseGet(obj, ops::emptyMap);
                    return codecGetter.apply(pair.getFirst()).decode(ops, object2).map((Function<? super Pair<Object, T>, ?>)Pair::getFirst);
                });
            }
            
            @Override
            public <T> RecordBuilder<T> encode(final V input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                final K object = keyGetter.apply(input);
                prefix.add(key1, codec.encodeStart(ops, object));
                final DataResult<T> dataResult = this.encode(codecGetter.apply(object), input, ops);
                if (dataResult.result().isEmpty() || !Objects.equals(dataResult.result().get(), ops.emptyMap())) {
                    prefix.add(key2, dataResult);
                }
                return prefix;
            }
            
            private <T, V2 extends V> DataResult<T> encode(final Codec<V2> valueCodec, final V value, final DynamicOps<T> ops) {
                return valueCodec.encodeStart(ops, value);
            }
        };
    }
    
    public static <A> Codec<Optional<A>> optionalEmptyMap(final Codec<A> codec) {
        return new Codec<Optional<A>>() {
            @Override
            public <T> DataResult<Pair<Optional<A>, T>> decode(final DynamicOps<T> ops, final T input) {
                return (DataResult<Pair<Optional<A>, T>>)(isEmptyMap(ops, input) ? DataResult.success(Pair.of(Optional.empty(), input)) : codec.decode(ops, input).map(pair -> pair.mapFirst(Optional::of)));
            }
            
            private static <T> boolean isEmptyMap(final DynamicOps<T> ops, final T value) {
                final Optional<MapLike<T>> optional = ops.getMap(value).result();
                return optional.isPresent() && optional.get().entries().findAny().isEmpty();
            }
            
            @Override
            public <T> DataResult<T> encode(final Optional<A> input, final DynamicOps<T> ops, final T value) {
                return input.isEmpty() ? DataResult.success(ops.emptyMap()) : codec.encode(input.get(), ops, value);
            }
        };
    }
    
    @Deprecated
    public static <E extends Enum<E>> Codec<E> legacyEnum(final Function<String, E> fromString) {
        return Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success((Object)fromString.apply(string));
            }
            catch (final IllegalArgumentException var3) {
                return DataResult.error(() -> "No value with id: " + string);
            }
        }, (Function<? super E, ?>)Enum::toString);
    }
    
    static {
        JSON = converter((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        JAVA = converter((DynamicOps<Object>)JavaOps.INSTANCE);
        NBT = converter((DynamicOps<Tag>)NbtOps.INSTANCE);
        VECTOR2F = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 2).map(list1 -> new Vector2f(list1.get(0), list1.get(1))), vector2fc -> List.of(vector2fc.x(), vector2fc.y()));
        VECTOR3F = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 3).map(list1 -> new Vector3f(list1.get(0), list1.get(1), list1.get(2))), vector3fc -> List.of(vector3fc.x(), vector3fc.y(), vector3fc.z()));
        VECTOR3I = Codec.INT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 3).map(list1 -> new Vector3i(list1.get(0), list1.get(1), list1.get(2))), vector3ic -> List.of(vector3ic.x(), vector3ic.y(), vector3ic.z()));
        VECTOR4F = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 4).map(list1 -> new Vector4f(list1.get(0), list1.get(1), list1.get(2), list1.get(3))), vector4fc -> List.of(vector4fc.x(), vector4fc.y(), vector4fc.z(), vector4fc.w()));
        QUATERNIONF_COMPONENTS = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 4).map(list1 -> new Quaternionf(list1.get(0), list1.get(1), list1.get(2), list1.get(3)).normalize()), quaternionfc -> List.of(quaternionfc.x(), quaternionfc.y(), quaternionfc.z(), quaternionfc.w()));
        AXISANGLE4F = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("angle").forGetter(axisAngle4f -> axisAngle4f.angle), ExtraCodecs.VECTOR3F.fieldOf("axis").forGetter(axisAngle4f -> new Vector3f(axisAngle4f.x, axisAngle4f.y, axisAngle4f.z))).apply(instance, AxisAngle4f::new));
        QUATERNIONF = Codec.withAlternative(ExtraCodecs.QUATERNIONF_COMPONENTS, ExtraCodecs.AXISANGLE4F.xmap((Function<? super AxisAngle4f, ? extends Quaternionfc>)Quaternionf::new, (Function<? super Quaternionfc, ? extends AxisAngle4f>)AxisAngle4f::new));
        MATRIX4F = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 16).map(list1 -> {
            final Matrix4f matrix4f = new Matrix4f();
            for (int i = 0; i < list1.size(); ++i) {
                matrix4f.setRowColumn(i >> 2, i & 0x3, (float)list1.get(i));
            }
            return matrix4f.determineProperties();
        }), matrix4fc -> {
            final FloatArrayList list2 = new FloatArrayList(16);
            for (int j = 0; j < 16; ++j) {
                ((FloatList)list2).add(matrix4fc.getRowColumn(j >> 2, j & 0x3));
            }
            return (FloatList)list2;
        });
        RGB_COLOR_CODEC = Codec.withAlternative((Codec<Integer>)Codec.INT, ExtraCodecs.VECTOR3F, vector3fc -> ARGB.colorFromFloat(1.0f, vector3fc.x(), vector3fc.y(), vector3fc.z()));
        ARGB_COLOR_CODEC = Codec.withAlternative((Codec<Integer>)Codec.INT, ExtraCodecs.VECTOR4F, vector4fc -> ARGB.colorFromFloat(vector4fc.w(), vector4fc.x(), vector4fc.y(), vector4fc.z()));
        STRING_RGB_COLOR = Codec.withAlternative(hexColor(6).xmap((Function<? super Integer, ? extends Integer>)ARGB::opaque, (Function<? super Integer, ? extends Integer>)ARGB::transparent), ExtraCodecs.RGB_COLOR_CODEC);
        STRING_ARGB_COLOR = Codec.withAlternative(hexColor(8), ExtraCodecs.ARGB_COLOR_CODEC);
        UNSIGNED_BYTE = Codec.BYTE.flatComapMap((Function<? super Object, ? extends Integer>)UnsignedBytes::toInt, integer -> (integer > 255) ? DataResult.error(() -> "Unsigned byte was too large: " + integer + " > 255") : DataResult.success(integer.byteValue()));
        NON_NEGATIVE_INT = intRangeWithMessage(0, Integer.MAX_VALUE, integer -> "Value must be non-negative: " + integer);
        POSITIVE_INT = intRangeWithMessage(1, Integer.MAX_VALUE, integer -> "Value must be positive: " + integer);
        NON_NEGATIVE_LONG = longRangeWithMessage(0L, Long.MAX_VALUE, _long -> "Value must be non-negative: " + _long);
        POSITIVE_LONG = longRangeWithMessage(1L, Long.MAX_VALUE, _long -> "Value must be positive: " + _long);
        NON_NEGATIVE_FLOAT = floatRangeMinInclusiveWithMessage(0.0f, Float.MAX_VALUE, _float -> "Value must be non-negative: " + _float);
        POSITIVE_FLOAT = floatRangeMinExclusiveWithMessage(0.0f, Float.MAX_VALUE, _float -> "Value must be positive: " + _float);
        PATTERN = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(Pattern.compile(string));
            }
            catch (final PatternSyntaxException var2) {
                return DataResult.error(() -> "Invalid regex pattern '" + string + "': " + var2.getMessage());
            }
        }, (Function<? super Pattern, ?>)Pattern::pattern);
        INSTANT_ISO8601 = temporalCodec(DateTimeFormatter.ISO_INSTANT).xmap((Function<? super TemporalAccessor, ? extends Instant>)Instant::from, (Function<? super Instant, ? extends TemporalAccessor>)Function.identity());
        BASE64_STRING = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(Base64.getDecoder().decode(string));
            }
            catch (final IllegalArgumentException var3) {
                return DataResult.error(() -> "Malformed base64 string");
            }
        }, bytes -> Base64.getEncoder().encodeToString(bytes));
        ESCAPED_STRING = Codec.STRING.comapFlatMap(string -> DataResult.success(StringEscapeUtils.unescapeJava(string)), (Function<? super String, ?>)StringEscapeUtils::escapeJava);
        TAG_OR_ELEMENT_ID = Codec.STRING.comapFlatMap(value -> value.startsWith("#") ? Identifier.read(value.substring(1)).map(identifier -> new TagOrElementLocation(identifier, true)) : Identifier.read(value).map(identifier -> new TagOrElementLocation(identifier, false)), (Function<? super TagOrElementLocation, ?>)TagOrElementLocation::decoratedId);
        toOptionalLong = (optional -> optional.map(OptionalLong::of).orElseGet(OptionalLong::empty));
        fromOptionalLong = (optionalLong -> optionalLong.isPresent() ? Optional.of(optionalLong.getAsLong()) : Optional.empty());
        BIT_SET = Codec.LONG_STREAM.xmap(longStream -> BitSet.valueOf(longStream.toArray()), bitSet -> Arrays.stream(bitSet.toLongArray()));
        PROPERTY = RecordCodecBuilder.create(instance -> instance.group(Codec.sizeLimitedString(64).fieldOf("name").forGetter(Property::name), Codec.sizeLimitedString(32767).fieldOf("value").forGetter(Property::value), Codec.sizeLimitedString(1024).optionalFieldOf("signature").forGetter(property -> Optional.ofNullable(property.signature()))).apply(instance, (string, string1, optional) -> new Property(string, string1, optional.orElse(null))));
        PROPERTY_MAP = Codec.either(Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).validate(map -> (map.size() > 16) ? DataResult.error(() -> "Cannot have more than 16 properties, but was " + map.size()) : DataResult.success(map)), ExtraCodecs.PROPERTY.sizeLimitedListOf(16)).xmap(either -> {
            final ImmutableMultimap.Builder<String, Property> builder = ImmutableMultimap.builder();
            either.ifLeft(map -> map.forEach((string, list) -> {
                list.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final String string2 = iterator.next();
                    builder.put(string, new Property(string, string2));
                }
            })).ifRight(list -> {
                list.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final Property property2 = iterator2.next();
                    builder.put(property2.name(), property2);
                }
                return;
            });
            return new PropertyMap(builder.build());
        }, propertyMap -> Either.right(((ForwardingMultimap<K, Property>)propertyMap).values().stream().toList()));
        PLAYER_NAME = Codec.string(0, 16).validate(value -> StringUtil.isValidPlayerName(value) ? DataResult.success(value) : DataResult.error(() -> "Player name contained disallowed characters: '" + value));
        AUTHLIB_GAME_PROFILE = gameProfileCodec(UUIDUtil.AUTHLIB_CODEC).codec();
        STORED_GAME_PROFILE = gameProfileCodec(UUIDUtil.CODEC);
        NON_EMPTY_STRING = Codec.STRING.validate(value -> value.isEmpty() ? DataResult.error(() -> "Expected non-empty string") : DataResult.success(value));
        CODEPOINT = Codec.STRING.comapFlatMap(string -> {
            final int[] ints = string.codePoints().toArray();
            return (ints.length != 1) ? DataResult.error(() -> "Expected one codepoint, got: " + string) : DataResult.success(ints[0]);
        }, (Function<? super Integer, ?>)Character::toString);
        RESOURCE_PATH_CODEC = Codec.STRING.validate(string -> Identifier.isValidPath(string) ? DataResult.success(string) : DataResult.error(() -> "Invalid string to use as a resource path element: " + string));
        UNTRUSTED_URI = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(Util.parseAndValidateUntrustedUri(string));
            }
            catch (final URISyntaxException var4) {
                final URISyntaxException obj;
                Objects.requireNonNull(obj);
                return DataResult.error(obj::getMessage);
            }
        }, (Function<? super URI, ?>)URI::toString);
        CHAT_STRING = Codec.STRING.validate(string -> {
            int k = 0;
            while (k < string.length()) {
                final char c = string.charAt(k);
                if (!StringUtil.isAllowedChatCharacter(c)) {
                    return DataResult.error(() -> "Disallowed chat character: '" + c);
                }
                else {
                    ++k;
                }
            }
            return (DataResult<Object>)DataResult.success(string);
        });
    }
    
    public static class LateBoundIdMapper<I, V>
    {
        private final BiMap<I, V> idToValue;
        
        public LateBoundIdMapper() {
            this.idToValue = (BiMap<I, V>)HashBiMap.create();
        }
        
        public Codec<V> codec(final Codec<I> idCodec) {
            final BiMap<V, I> map = this.idToValue.inverse();
            final BiMap<I, V> idToValue = this.idToValue;
            Objects.requireNonNull(idToValue);
            final Function<Object, Object> idToValue2 = (Function<Object, Object>)idToValue::get;
            final BiMap<V, I> obj = map;
            Objects.requireNonNull(obj);
            return ExtraCodecs.idResolverCodec(idCodec, (Function<I, V>)idToValue2, (Function<V, I>)obj::get);
        }
        
        public LateBoundIdMapper<I, V> put(final I id, final V value) {
            Objects.requireNonNull(value, () -> "Value for " + String.valueOf(id) + " is null");
            this.idToValue.put(id, value);
            return this;
        }
        
        public Set<V> values() {
            return Collections.unmodifiableSet((Set<? extends V>)this.idToValue.values());
        }
    }
    
    record StrictUnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements Codec<Map<K, V>>, BaseMapCodec<K, V> {
        @Override
        public <T> DataResult<Map<K, V>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
            final ImmutableMap.Builder<K, V> builder = ImmutableMap.builder();
            for (final Pair<T, T> pair : input.entries().toList()) {
                final DataResult<K> dataResult = this.keyCodec().parse(ops, pair.getFirst());
                final DataResult<V> dataResult2 = this.elementCodec().parse(ops, pair.getSecond());
                final DataResult<Pair<K, V>> dataResult3 = (DataResult<Pair<K, V>>)dataResult.apply2stable(Pair::of, dataResult2);
                final Optional<DataResult.Error<Pair<K, V>>> optional = dataResult3.error();
                if (optional.isPresent()) {
                    final String string = optional.get().message();
                    return DataResult.error(() -> dataResult.result().isPresent() ? ("Map entry '" + String.valueOf(dataResult.result().get()) + "' : " + string) : string);
                }
                if (!dataResult3.result().isPresent()) {
                    return DataResult.error(() -> "Empty or invalid map contents are not allowed");
                }
                final Pair<K, V> pair2 = dataResult3.result().get();
                builder.put(pair2.getFirst(), pair2.getSecond());
            }
            final Map<K, V> map = builder.build();
            return DataResult.success(map);
        }
        
        @Override
        public <T> DataResult<Pair<Map<K, V>, T>> decode(final DynamicOps<T> ops, final T input) {
            return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(mapLike -> this.decode((DynamicOps<Object>)ops, mapLike)).map(map -> Pair.of(map, input));
        }
        
        @Override
        public <T> DataResult<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final T value) {
            return this.encode(input, ops, ops.mapBuilder()).build(value);
        }
        
        @Override
        public String toString() {
            return "StrictUnboundedMapCodec[" + String.valueOf(this.keyCodec) + " -> " + String.valueOf(this.elementCodec);
        }
    }
    
    record TagOrElementLocation(Identifier id, boolean tag) {
        @Override
        public String toString() {
            return this.decoratedId();
        }
        
        private String decoratedId() {
            return this.tag ? ("#" + String.valueOf(this.id)) : this.id.toString();
        }
    }
}
