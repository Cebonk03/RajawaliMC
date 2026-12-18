// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import com.google.common.hash.Hashing;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.mojang.serialization.MapLike;
import java.util.List;
import java.util.function.Function;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.RecordBuilder;
import java.util.stream.LongStream;
import java.util.stream.IntStream;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import com.google.common.hash.Hasher;
import java.util.Objects;
import com.google.common.hash.HashFunction;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Comparator;
import com.mojang.serialization.DataResult;
import com.google.common.hash.HashCode;
import com.mojang.serialization.DynamicOps;

public class HashOps implements DynamicOps<HashCode>
{
    private static final byte TAG_EMPTY = 1;
    private static final byte TAG_MAP_START = 2;
    private static final byte TAG_MAP_END = 3;
    private static final byte TAG_LIST_START = 4;
    private static final byte TAG_LIST_END = 5;
    private static final byte TAG_BYTE = 6;
    private static final byte TAG_SHORT = 7;
    private static final byte TAG_INT = 8;
    private static final byte TAG_LONG = 9;
    private static final byte TAG_FLOAT = 10;
    private static final byte TAG_DOUBLE = 11;
    private static final byte TAG_STRING = 12;
    private static final byte TAG_BOOLEAN = 13;
    private static final byte TAG_BYTE_ARRAY_START = 14;
    private static final byte TAG_BYTE_ARRAY_END = 15;
    private static final byte TAG_INT_ARRAY_START = 16;
    private static final byte TAG_INT_ARRAY_END = 17;
    private static final byte TAG_LONG_ARRAY_START = 18;
    private static final byte TAG_LONG_ARRAY_END = 19;
    private static final byte[] EMPTY_PAYLOAD;
    private static final byte[] FALSE_PAYLOAD;
    private static final byte[] TRUE_PAYLOAD;
    public static final byte[] EMPTY_MAP_PAYLOAD;
    public static final byte[] EMPTY_LIST_PAYLOAD;
    private static final DataResult<Object> UNSUPPORTED_OPERATION_ERROR;
    private static final Comparator<HashCode> HASH_COMPARATOR;
    private static final Comparator<Map.Entry<HashCode, HashCode>> MAP_ENTRY_ORDER;
    private static final Comparator<Pair<HashCode, HashCode>> MAPLIKE_ENTRY_ORDER;
    public static final HashOps CRC32C_INSTANCE;
    final HashFunction hashFunction;
    final HashCode empty;
    private final HashCode emptyMap;
    private final HashCode emptyList;
    private final HashCode trueHash;
    private final HashCode falseHash;
    
    public HashOps(final HashFunction hashFunction) {
        this.hashFunction = hashFunction;
        this.empty = hashFunction.hashBytes(HashOps.EMPTY_PAYLOAD);
        this.emptyMap = hashFunction.hashBytes(HashOps.EMPTY_MAP_PAYLOAD);
        this.emptyList = hashFunction.hashBytes(HashOps.EMPTY_LIST_PAYLOAD);
        this.falseHash = hashFunction.hashBytes(HashOps.FALSE_PAYLOAD);
        this.trueHash = hashFunction.hashBytes(HashOps.TRUE_PAYLOAD);
    }
    
    @Override
    public HashCode empty() {
        return this.empty;
    }
    
    @Override
    public HashCode emptyMap() {
        return this.emptyMap;
    }
    
    @Override
    public HashCode emptyList() {
        return this.emptyList;
    }
    
    @Override
    public HashCode createNumeric(final Number i) {
        Objects.requireNonNull(i);
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_61.invoke(i, false)) {
            case 0 -> {
                final Byte _byte = (Byte)i;
                yield this.createByte((byte)_byte);
            }
            case 1 -> {
                final Short _short = (Short)i;
                yield this.createShort((short)_short);
            }
            case 2 -> {
                final Integer integer = (Integer)i;
                yield this.createInt((int)integer);
            }
            case 3 -> {
                final Long _long = (Long)i;
                yield this.createLong((long)_long);
            }
            case 4 -> {
                final Double _double = (Double)i;
                yield this.createDouble((double)_double);
            }
            case 5 -> {
                final Float _float = (Float)i;
                yield this.createFloat((float)_float);
            }
            default -> this.createDouble(i.doubleValue());
        };
    }
    
    @Override
    public HashCode createByte(final byte value) {
        return this.hashFunction.newHasher(2).putByte((byte)6).putByte(value).hash();
    }
    
    @Override
    public HashCode createShort(final short value) {
        return this.hashFunction.newHasher(3).putByte((byte)7).putShort(value).hash();
    }
    
    @Override
    public HashCode createInt(final int value) {
        return this.hashFunction.newHasher(5).putByte((byte)8).putInt(value).hash();
    }
    
    @Override
    public HashCode createLong(final long value) {
        return this.hashFunction.newHasher(9).putByte((byte)9).putLong(value).hash();
    }
    
    @Override
    public HashCode createFloat(final float value) {
        return this.hashFunction.newHasher(5).putByte((byte)10).putFloat(value).hash();
    }
    
    @Override
    public HashCode createDouble(final double value) {
        return this.hashFunction.newHasher(9).putByte((byte)11).putDouble(value).hash();
    }
    
    @Override
    public HashCode createString(final String value) {
        return this.hashFunction.newHasher().putByte((byte)12).putInt(value.length()).putUnencodedChars((CharSequence)value).hash();
    }
    
    @Override
    public HashCode createBoolean(final boolean value) {
        return value ? this.trueHash : this.falseHash;
    }
    
    private static Hasher hashMap(final Hasher hasher, final Map<HashCode, HashCode> map) {
        hasher.putByte((byte)2);
        map.entrySet().stream().sorted((Comparator<? super Object>)HashOps.MAP_ENTRY_ORDER).forEach(entry -> hasher.putBytes(entry.getKey().asBytes()).putBytes(entry.getValue().asBytes()));
        hasher.putByte((byte)3);
        return hasher;
    }
    
    static Hasher hashMap(final Hasher hasher, final Stream<Pair<HashCode, HashCode>> map) {
        hasher.putByte((byte)2);
        map.sorted(HashOps.MAPLIKE_ENTRY_ORDER).forEach(pair -> hasher.putBytes(pair.getFirst().asBytes()).putBytes(pair.getSecond().asBytes()));
        hasher.putByte((byte)3);
        return hasher;
    }
    
    @Override
    public HashCode createMap(final Stream<Pair<HashCode, HashCode>> map) {
        return hashMap(this.hashFunction.newHasher(), map).hash();
    }
    
    @Override
    public HashCode createMap(final Map<HashCode, HashCode> map) {
        return hashMap(this.hashFunction.newHasher(), map).hash();
    }
    
    @Override
    public HashCode createList(final Stream<HashCode> input) {
        final Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte)4);
        input.forEach(hashCode -> hasher.putBytes(hashCode.asBytes()));
        hasher.putByte((byte)5);
        return hasher.hash();
    }
    
    @Override
    public HashCode createByteList(final ByteBuffer input) {
        final Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte)14);
        hasher.putBytes(input);
        hasher.putByte((byte)15);
        return hasher.hash();
    }
    
    @Override
    public HashCode createIntList(final IntStream input) {
        final Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte)16);
        final Hasher obj = hasher;
        Objects.requireNonNull(obj);
        input.forEach(obj::putInt);
        hasher.putByte((byte)17);
        return hasher.hash();
    }
    
    @Override
    public HashCode createLongList(final LongStream input) {
        final Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte)18);
        final Hasher obj = hasher;
        Objects.requireNonNull(obj);
        input.forEach(obj::putLong);
        hasher.putByte((byte)19);
        return hasher.hash();
    }
    
    @Override
    public HashCode remove(final HashCode input, final String key) {
        return input;
    }
    
    @Override
    public RecordBuilder<HashCode> mapBuilder() {
        return new MapHashBuilder();
    }
    
    @Override
    public ListBuilder<HashCode> listBuilder() {
        return new ListHashBuilder();
    }
    
    @Override
    public String toString() {
        return "Hash " + String.valueOf(this.hashFunction);
    }
    
    @Override
    public <U> U convertTo(final DynamicOps<U> outOps, final HashCode input) {
        throw new UnsupportedOperationException("Can't convert from this type");
    }
    
    @Override
    public Number getNumberValue(final HashCode input, final Number defaultValue) {
        return defaultValue;
    }
    
    @Override
    public HashCode set(final HashCode input, final String key, final HashCode value) {
        return input;
    }
    
    @Override
    public HashCode update(final HashCode input, final String key, final Function<HashCode, HashCode> function) {
        return input;
    }
    
    @Override
    public HashCode updateGeneric(final HashCode input, final HashCode key, final Function<HashCode, HashCode> function) {
        return input;
    }
    
    private static <T> DataResult<T> unsupported() {
        return (DataResult<T>)HashOps.UNSUPPORTED_OPERATION_ERROR;
    }
    
    @Override
    public DataResult<HashCode> get(final HashCode input, final String key) {
        return unsupported();
    }
    
    @Override
    public DataResult<HashCode> getGeneric(final HashCode input, final HashCode key) {
        return unsupported();
    }
    
    @Override
    public DataResult<Number> getNumberValue(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<Boolean> getBooleanValue(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<String> getStringValue(final HashCode input) {
        return unsupported();
    }
    
    boolean isEmpty(final HashCode value) {
        return value.equals(this.empty);
    }
    
    @Override
    public DataResult<HashCode> mergeToList(final HashCode list, final HashCode value) {
        return this.isEmpty(list) ? DataResult.success(this.createList(Stream.of(value))) : unsupported();
    }
    
    @Override
    public DataResult<HashCode> mergeToList(final HashCode list, final List<HashCode> values) {
        return this.isEmpty(list) ? DataResult.success(this.createList(values.stream())) : unsupported();
    }
    
    @Override
    public DataResult<HashCode> mergeToMap(final HashCode map, final HashCode key, final HashCode value) {
        return this.isEmpty(map) ? DataResult.success(this.createMap(Map.of(key, value))) : unsupported();
    }
    
    @Override
    public DataResult<HashCode> mergeToMap(final HashCode map, final Map<HashCode, HashCode> values) {
        return this.isEmpty(map) ? DataResult.success(this.createMap(values)) : unsupported();
    }
    
    @Override
    public DataResult<HashCode> mergeToMap(final HashCode map, final MapLike<HashCode> values) {
        return this.isEmpty(map) ? DataResult.success(this.createMap(values.entries())) : unsupported();
    }
    
    @Override
    public DataResult<Stream<Pair<HashCode, HashCode>>> getMapValues(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<Consumer<BiConsumer<HashCode, HashCode>>> getMapEntries(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<Stream<HashCode>> getStream(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<Consumer<Consumer<HashCode>>> getList(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<MapLike<HashCode>> getMap(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<ByteBuffer> getByteBuffer(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<IntStream> getIntStream(final HashCode input) {
        return unsupported();
    }
    
    @Override
    public DataResult<LongStream> getLongStream(final HashCode input) {
        return unsupported();
    }
    
    static {
        EMPTY_PAYLOAD = new byte[] { 1 };
        FALSE_PAYLOAD = new byte[] { 13, 0 };
        TRUE_PAYLOAD = new byte[] { 13, 1 };
        EMPTY_MAP_PAYLOAD = new byte[] { 2, 3 };
        EMPTY_LIST_PAYLOAD = new byte[] { 4, 5 };
        UNSUPPORTED_OPERATION_ERROR = DataResult.error(() -> "Unsupported operation");
        HASH_COMPARATOR = Comparator.comparingLong(HashCode::padToLong);
        MAP_ENTRY_ORDER = Map.Entry.comparingByKey((Comparator<? super Object>)HashOps.HASH_COMPARATOR).thenComparing(Map.Entry.comparingByValue((Comparator<? super Object>)HashOps.HASH_COMPARATOR));
        MAPLIKE_ENTRY_ORDER = Comparator.comparing((Function<? super Pair<HashCode, HashCode>, ?>)Pair::getFirst, (Comparator<? super Object>)HashOps.HASH_COMPARATOR).thenComparing((Function<? super Pair<HashCode, HashCode>, ?>)Pair::getSecond, (Comparator<? super Object>)HashOps.HASH_COMPARATOR);
        CRC32C_INSTANCE = new HashOps(Hashing.crc32c());
    }
    
    class ListHashBuilder extends AbstractListBuilder<HashCode, Hasher>
    {
        public ListHashBuilder() {
            super(HashOps.this);
        }
        
        @Override
        protected Hasher initBuilder() {
            return HashOps.this.hashFunction.newHasher().putByte((byte)4);
        }
        
        @Override
        protected Hasher append(final Hasher builder, final HashCode value) {
            return builder.putBytes(value.asBytes());
        }
        
        @Override
        protected DataResult<HashCode> build(final Hasher builder, final HashCode prefix) {
            assert prefix.equals(HashOps.this.empty);
            builder.putByte((byte)5);
            return DataResult.success(builder.hash());
        }
    }
    
    final class MapHashBuilder extends RecordBuilder.AbstractUniversalBuilder<HashCode, List<Pair<HashCode, HashCode>>>
    {
        public MapHashBuilder() {
            super(HashOps.this);
        }
        
        @Override
        protected List<Pair<HashCode, HashCode>> initBuilder() {
            return new ArrayList<Pair<HashCode, HashCode>>();
        }
        
        @Override
        protected List<Pair<HashCode, HashCode>> append(final HashCode key, final HashCode value, final List<Pair<HashCode, HashCode>> builder) {
            builder.add(Pair.of(key, value));
            return builder;
        }
        
        @Override
        protected DataResult<HashCode> build(final List<Pair<HashCode, HashCode>> builder, final HashCode prefix) {
            assert HashOps.this.isEmpty(prefix);
            return DataResult.success(HashOps.hashMap(HashOps.this.hashFunction.newHasher(), builder.stream()).hash());
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_61
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_61.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_61.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_61.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_61.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_61.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), Byte.class, Short.class, Integer.class, Long.class, Double.class, Float.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_61.fence = 1;
                ProcyonInvokeDynamicHelper_61.handle = handle;
                ProcyonInvokeDynamicHelper_61.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_61.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
