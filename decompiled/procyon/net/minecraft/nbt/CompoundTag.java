// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import java.io.DataInput;
import java.util.Objects;
import java.util.HashMap;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.Collection;
import java.util.Set;
import java.io.IOException;
import java.util.Iterator;
import java.io.DataOutput;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public final class CompoundTag implements Tag
{
    private static final Logger LOGGER;
    public static final Codec<CompoundTag> CODEC;
    private static final int SELF_SIZE_IN_BYTES = 48;
    private static final int MAP_ENTRY_SIZE_IN_BYTES = 32;
    public static final TagType<CompoundTag> TYPE;
    private final Map<String, Tag> tags;
    
    CompoundTag(final Map<String, Tag> tags) {
        this.tags = tags;
    }
    
    public CompoundTag() {
        this(new Object2ObjectOpenHashMap<String, Tag>(8, 0.8f));
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        for (final String string : this.tags.keySet()) {
            final Tag tag = this.tags.get(string);
            writeNamedTag(string, tag, output);
        }
        output.writeByte(0);
    }
    
    @Override
    public int sizeInBytes() {
        int i = 48;
        for (final Map.Entry<String, Tag> entry : this.tags.entrySet()) {
            i += 28 + 2 * entry.getKey().length();
            i += 36;
            i += entry.getValue().sizeInBytes();
        }
        return i;
    }
    
    public Set<String> keySet() {
        return this.tags.keySet();
    }
    
    public Set<Map.Entry<String, Tag>> entrySet() {
        return this.tags.entrySet();
    }
    
    public Collection<Tag> values() {
        return this.tags.values();
    }
    
    public void forEach(final BiConsumer<String, Tag> action) {
        this.tags.forEach(action);
    }
    
    @Override
    public byte getId() {
        return 10;
    }
    
    @Override
    public TagType<CompoundTag> getType() {
        return CompoundTag.TYPE;
    }
    
    public int size() {
        return this.tags.size();
    }
    
    public Tag put(final String key, final Tag value) {
        return this.tags.put(key, value);
    }
    
    public void putByte(final String key, final byte value) {
        this.tags.put(key, ByteTag.valueOf(value));
    }
    
    public void putShort(final String key, final short value) {
        this.tags.put(key, ShortTag.valueOf(value));
    }
    
    public void putInt(final String key, final int value) {
        this.tags.put(key, IntTag.valueOf(value));
    }
    
    public void putLong(final String key, final long value) {
        this.tags.put(key, LongTag.valueOf(value));
    }
    
    public void putFloat(final String key, final float value) {
        this.tags.put(key, FloatTag.valueOf(value));
    }
    
    public void putDouble(final String key, final double value) {
        this.tags.put(key, DoubleTag.valueOf(value));
    }
    
    public void putString(final String key, final String value) {
        this.tags.put(key, StringTag.valueOf(value));
    }
    
    public void putByteArray(final String key, final byte[] value) {
        this.tags.put(key, new ByteArrayTag(value));
    }
    
    public void putIntArray(final String key, final int[] value) {
        this.tags.put(key, new IntArrayTag(value));
    }
    
    public void putLongArray(final String key, final long[] value) {
        this.tags.put(key, new LongArrayTag(value));
    }
    
    public void putBoolean(final String key, final boolean value) {
        this.tags.put(key, ByteTag.valueOf(value));
    }
    
    public Tag get(final String key) {
        return this.tags.get(key);
    }
    
    public boolean contains(final String key) {
        return this.tags.containsKey(key);
    }
    
    private Optional<Tag> getOptional(final String key) {
        return Optional.ofNullable(this.tags.get(key));
    }
    
    public Optional<Byte> getByte(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Byte>>)Tag::asByte);
    }
    
    public byte getByteOr(final String key, final byte defaultValue) {
        final NumericTag value = this.tags.get(key);
        byte byteValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            byteValue = numericTag.byteValue();
        }
        else {
            byteValue = defaultValue;
        }
        return byteValue;
    }
    
    public Optional<Short> getShort(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Short>>)Tag::asShort);
    }
    
    public short getShortOr(final String key, final short defaultValue) {
        final NumericTag value = this.tags.get(key);
        short shortValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            shortValue = numericTag.shortValue();
        }
        else {
            shortValue = defaultValue;
        }
        return shortValue;
    }
    
    public Optional<Integer> getInt(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Integer>>)Tag::asInt);
    }
    
    public int getIntOr(final String key, final int defaultValue) {
        final NumericTag value = this.tags.get(key);
        int intValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            intValue = numericTag.intValue();
        }
        else {
            intValue = defaultValue;
        }
        return intValue;
    }
    
    public Optional<Long> getLong(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Long>>)Tag::asLong);
    }
    
    public long getLongOr(final String key, final long defaultValue) {
        final NumericTag value = this.tags.get(key);
        long longValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            longValue = numericTag.longValue();
        }
        else {
            longValue = defaultValue;
        }
        return longValue;
    }
    
    public Optional<Float> getFloat(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Float>>)Tag::asFloat);
    }
    
    public float getFloatOr(final String key, final float defaultValue) {
        final NumericTag value = this.tags.get(key);
        float floatValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            floatValue = numericTag.floatValue();
        }
        else {
            floatValue = defaultValue;
        }
        return floatValue;
    }
    
    public Optional<Double> getDouble(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Double>>)Tag::asDouble);
    }
    
    public double getDoubleOr(final String key, final double defaultValue) {
        final NumericTag value = this.tags.get(key);
        double doubleValue;
        if (value instanceof NumericTag) {
            final NumericTag numericTag = value;
            doubleValue = numericTag.doubleValue();
        }
        else {
            doubleValue = defaultValue;
        }
        return doubleValue;
    }
    
    public Optional<String> getString(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends String>>)Tag::asString);
    }
    
    public String getStringOr(final String key, final String defaultValue) {
        final StringTag value = this.tags.get(key);
        Label_0041: {
            if (!(value instanceof StringTag)) {
                break Label_0041;
            }
            final StringTag stringTag = value;
            try {
                String value2;
                final String var8 = value2 = stringTag.value();
                return value2;
                value2 = defaultValue;
                return value2;
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    public Optional<byte[]> getByteArray(final String key) {
        final ByteArrayTag value = this.tags.get(key);
        Optional<byte[]> optional;
        if (value instanceof ByteArrayTag) {
            final ByteArrayTag byteArrayTag = value;
            optional = Optional.of(byteArrayTag.getAsByteArray());
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public Optional<int[]> getIntArray(final String key) {
        final IntArrayTag value = this.tags.get(key);
        Optional<int[]> optional;
        if (value instanceof IntArrayTag) {
            final IntArrayTag intArrayTag = value;
            optional = Optional.of(intArrayTag.getAsIntArray());
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public Optional<long[]> getLongArray(final String key) {
        final LongArrayTag value = this.tags.get(key);
        Optional<long[]> optional;
        if (value instanceof LongArrayTag) {
            final LongArrayTag longArrayTag = value;
            optional = Optional.of(longArrayTag.getAsLongArray());
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public Optional<CompoundTag> getCompound(final String key) {
        final CompoundTag value = this.tags.get(key);
        Optional<CompoundTag> optional;
        if (value instanceof CompoundTag) {
            final CompoundTag compoundTag = value;
            optional = Optional.of(compoundTag);
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public CompoundTag getCompoundOrEmpty(final String key) {
        return this.getCompound(key).orElseGet(CompoundTag::new);
    }
    
    public Optional<ListTag> getList(final String key) {
        final ListTag value = this.tags.get(key);
        Optional<ListTag> optional;
        if (value instanceof ListTag) {
            final ListTag listTag = value;
            optional = Optional.of(listTag);
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public ListTag getListOrEmpty(final String key) {
        return this.getList(key).orElseGet(ListTag::new);
    }
    
    public Optional<Boolean> getBoolean(final String key) {
        return this.getOptional(key).flatMap((Function<? super Tag, ? extends Optional<? extends Boolean>>)Tag::asBoolean);
    }
    
    public boolean getBooleanOr(final String key, final boolean defaultValue) {
        return this.getByteOr(key, (byte)(defaultValue ? 1 : 0)) != 0;
    }
    
    public Tag remove(final String key) {
        return this.tags.remove(key);
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitCompound(this);
        return stringTagVisitor.build();
    }
    
    public boolean isEmpty() {
        return this.tags.isEmpty();
    }
    
    protected CompoundTag shallowCopy() {
        return new CompoundTag(new HashMap<String, Tag>(this.tags));
    }
    
    @Override
    public CompoundTag copy() {
        final Object2ObjectOpenHashMap<String, Tag> ret = new Object2ObjectOpenHashMap<String, Tag>(this.tags.size(), 0.8f);
        final Iterator<Map.Entry<String, Tag>> iterator = (this.tags instanceof Object2ObjectOpenHashMap) ? ((Object2ObjectOpenHashMap)this.tags).object2ObjectEntrySet().fastIterator() : this.tags.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<String, Tag> entry = iterator.next();
            ret.put(entry.getKey(), entry.getValue().copy());
        }
        return new CompoundTag(ret);
    }
    
    @Override
    public Optional<CompoundTag> asCompound() {
        return Optional.of(this);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof CompoundTag && Objects.equals(this.tags, ((CompoundTag)other).tags));
    }
    
    @Override
    public int hashCode() {
        return this.tags.hashCode();
    }
    
    private static void writeNamedTag(final String name, final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            output.writeUTF(name);
            tag.write(output);
        }
    }
    
    static Tag readNamedTagData(final TagType<?> type, final String name, final DataInput input, final NbtAccounter accounter) {
        try {
            return (Tag)type.load(input, accounter);
        }
        catch (final IOException var7) {
            final CrashReport crashReport = CrashReport.forThrowable(var7, "Loading NBT data");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.setDetail("Tag name", name);
            crashReportCategory.setDetail("Tag type", type.getName());
            throw new ReportedNbtException(crashReport);
        }
    }
    
    public CompoundTag merge(final CompoundTag other) {
        for (final String string : other.tags.keySet()) {
            final Tag tag = other.tags.get(string);
            if (tag instanceof final CompoundTag compoundTag) {
                final CompoundTag value = this.tags.get(string);
                if (value instanceof CompoundTag) {
                    final CompoundTag compoundTag2 = value;
                    compoundTag2.merge(compoundTag);
                    continue;
                }
            }
            this.put(string, tag.copy());
        }
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitCompound(this);
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        for (final Map.Entry<String, Tag> entry : this.tags.entrySet()) {
            final Tag tag = entry.getValue();
            final TagType<?> type = tag.getType();
            StreamTagVisitor.EntryResult entryResult = visitor.visitEntry(type);
            switch (entryResult) {
                case HALT: {
                    return StreamTagVisitor.ValueResult.HALT;
                }
                case BREAK: {
                    return visitor.visitContainerEnd();
                }
                case SKIP: {
                    continue;
                }
                default: {
                    entryResult = visitor.visitEntry(type, entry.getKey());
                    switch (entryResult) {
                        case HALT: {
                            return StreamTagVisitor.ValueResult.HALT;
                        }
                        case BREAK: {
                            return visitor.visitContainerEnd();
                        }
                        case SKIP: {
                            continue;
                        }
                        default: {
                            final StreamTagVisitor.ValueResult valueResult = tag.accept(visitor);
                            switch (valueResult) {
                                case HALT: {
                                    return StreamTagVisitor.ValueResult.HALT;
                                }
                                case BREAK: {
                                    return visitor.visitContainerEnd();
                                }
                                default: {
                                    continue;
                                }
                            }
                            break;
                        }
                    }
                    break;
                }
            }
        }
        return visitor.visitContainerEnd();
    }
    
    public <T> void store(final String key, final Codec<T> codec, final T data) {
        this.store(key, codec, NbtOps.INSTANCE, data);
    }
    
    public <T> void storeNullable(final String key, final Codec<T> codec, final T data) {
        if (data != null) {
            this.store(key, (Codec<Object>)codec, data);
        }
    }
    
    public <T> void store(final String key, final Codec<T> codec, final DynamicOps<Tag> ops, final T data) {
        this.put(key, codec.encodeStart(ops, data).getOrThrow());
    }
    
    public <T> void storeNullable(final String key, final Codec<T> codec, final DynamicOps<Tag> ops, final T data) {
        if (data != null) {
            this.store(key, (Codec<Object>)codec, ops, data);
        }
    }
    
    public <T> void store(final MapCodec<T> mapCodec, final T data) {
        this.store(mapCodec, NbtOps.INSTANCE, data);
    }
    
    public <T> void store(final MapCodec<T> mapCodec, final DynamicOps<Tag> ops, final T data) {
        this.merge(mapCodec.encoder().encodeStart((DynamicOps<CompoundTag>)ops, data).getOrThrow());
    }
    
    public <T> Optional<T> read(final String key, final Codec<T> codec) {
        return this.read(key, codec, NbtOps.INSTANCE);
    }
    
    public <T> Optional<T> read(final String key, final Codec<T> codec, final DynamicOps<Tag> ops) {
        final Tag tag = this.get(key);
        return (tag == null) ? Optional.empty() : codec.parse(ops, tag).resultOrPartial(string -> CompoundTag.LOGGER.error("Failed to read field ({}={}): {}", key, tag, string));
    }
    
    public <T> Optional<T> read(final MapCodec<T> mapCodec) {
        return this.read(mapCodec, NbtOps.INSTANCE);
    }
    
    public <T> Optional<T> read(final MapCodec<T> mapCodec, final DynamicOps<Tag> ops) {
        return mapCodec.decode(ops, (MapLike<Tag>)ops.getMap(this).getOrThrow()).resultOrPartial(string -> CompoundTag.LOGGER.error("Failed to read value ({}): {}", this, string));
    }
    
    public <T> Optional<T> readQuiet(final String key, final Codec<T> codec) {
        return this.readQuiet(key, codec, NbtOps.INSTANCE);
    }
    
    public <T> Optional<T> readQuiet(final String key, final Codec<T> codec, final DynamicOps<Tag> ops) {
        final Tag tag = this.get(key);
        return (tag == null) ? Optional.empty() : codec.parse(ops, tag).resultOrPartial();
    }
    
    public <T> Optional<T> readQuiet(final MapCodec<T> mapCodec) {
        return this.readQuiet(mapCodec, NbtOps.INSTANCE);
    }
    
    public <T> Optional<T> readQuiet(final MapCodec<T> mapCodec, final DynamicOps<Tag> ops) {
        return mapCodec.decode(ops, (MapLike<Tag>)ops.getMap(this).getOrThrow()).resultOrPartial();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = Codec.PASSTHROUGH.comapFlatMap(tag -> {
            final Tag tag2 = tag.convert(NbtOps.INSTANCE).getValue();
            Object o;
            if (tag2 instanceof final CompoundTag compoundTag) {
                o = DataResult.success((compoundTag == tag.getValue()) ? compoundTag.copy() : compoundTag);
            }
            else {
                o = DataResult.error(() -> "Not a compound tag: " + String.valueOf(tag1));
            }
            return o;
        }, tag -> new Dynamic((DynamicOps<Object>)NbtOps.INSTANCE, tag.copy()));
        TYPE = new TagType.VariableSize<CompoundTag>() {
            @Override
            public CompoundTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                CompoundTag var3;
                try {
                    var3 = loadCompound(input, accounter);
                }
                finally {
                    accounter.popDepth();
                }
                return var3;
            }
            
            private static CompoundTag loadCompound(final DataInput input, final NbtAccounter nbtAccounter) throws IOException {
                nbtAccounter.accountBytes(48L);
                final Object2ObjectOpenHashMap<String, Tag> map = new Object2ObjectOpenHashMap<String, Tag>(8, 0.8f);
                byte b;
                while ((b = input.readByte()) != 0) {
                    final String string = readString(input, nbtAccounter);
                    final Tag namedTagData = CompoundTag.readNamedTagData(TagTypes.getType(b), string, input, nbtAccounter);
                    if (map.put(string, namedTagData) == null) {
                        nbtAccounter.accountBytes(36L);
                    }
                }
                return new CompoundTag(map);
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                StreamTagVisitor.ValueResult var4;
                try {
                    var4 = parseCompound(input, visitor, accounter);
                }
                finally {
                    accounter.popDepth();
                }
                return var4;
            }
            
            private static StreamTagVisitor.ValueResult parseCompound(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter nbtAccounter) throws IOException {
                nbtAccounter.accountBytes(48L);
                byte b = 0;
            Label_0239:
                while ((b = input.readByte()) != 0) {
                    final TagType<?> type = TagTypes.getType(b);
                    switch (visitor.visitEntry(type)) {
                        case HALT: {
                            return StreamTagVisitor.ValueResult.HALT;
                        }
                        case BREAK: {
                            StringTag.skipString(input);
                            type.skip(input, nbtAccounter);
                            break Label_0239;
                        }
                        case SKIP: {
                            StringTag.skipString(input);
                            type.skip(input, nbtAccounter);
                            continue;
                        }
                        default: {
                            final String string = readString(input, nbtAccounter);
                            switch (visitor.visitEntry(type, string)) {
                                case HALT: {
                                    return StreamTagVisitor.ValueResult.HALT;
                                }
                                case BREAK: {
                                    type.skip(input, nbtAccounter);
                                    break Label_0239;
                                }
                                case SKIP: {
                                    type.skip(input, nbtAccounter);
                                    continue;
                                }
                                default: {
                                    nbtAccounter.accountBytes(36L);
                                    switch (type.parse(input, visitor, nbtAccounter)) {
                                        case HALT: {
                                            return StreamTagVisitor.ValueResult.HALT;
                                        }
                                        default: {
                                            continue;
                                        }
                                    }
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
                if (b != 0) {
                    while ((b = input.readByte()) != 0) {
                        StringTag.skipString(input);
                        TagTypes.getType(b).skip(input, nbtAccounter);
                    }
                }
                return visitor.visitContainerEnd();
            }
            
            private static String readString(final DataInput input, final NbtAccounter accounter) throws IOException {
                final String utf = input.readUTF();
                accounter.accountBytes(28L);
                accounter.accountBytes(2L, utf.length());
                return utf;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                try {
                    byte b;
                    while ((b = input.readByte()) != 0) {
                        StringTag.skipString(input);
                        TagTypes.getType(b).skip(input, accounter);
                    }
                }
                finally {
                    accounter.popDepth();
                }
            }
            
            @Override
            public String getName() {
                return "COMPOUND";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Compound";
            }
        };
    }
}
