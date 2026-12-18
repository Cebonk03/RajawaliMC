/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.lang.runtime.SwitchBootstraps;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public class NbtOps
implements DynamicOps<Tag> {
    public static final NbtOps INSTANCE = new NbtOps();
    private static transient /* synthetic */ String cFetfvVtYf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtOps() {
    }

    @Override
    public Tag empty() {
        return EndTag.INSTANCE;
    }

    @Override
    public Tag emptyList() {
        return new ListTag();
    }

    @Override
    public Tag emptyMap() {
        return new CompoundTag();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public <U> U convertTo(DynamicOps<U> outOps, Tag input) {
        Tag tag = input;
        Objects.requireNonNull(tag);
        Tag tag2 = tag;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{EndTag.class, ByteTag.class, ShortTag.class, IntTag.class, LongTag.class, FloatTag.class, DoubleTag.class, ByteArrayTag.class, StringTag.class, ListTag.class, CompoundTag.class, IntArrayTag.class, LongArrayTag.class}, (Object)tag2, n)) {
            case 0: {
                EndTag endTag = (EndTag)tag2;
                U u = outOps.empty();
                return u;
            }
            case 1: {
                U u;
                ByteTag byteTag = (ByteTag)tag2;
                try {
                    byte by;
                    byte var34 = by = byteTag.value();
                    u = outOps.createByte(var34);
                    return u;
                }
                catch (Throwable throwable) {
                    throw new MatchException(throwable.toString(), throwable);
                }
            }
            case 2: {
                U u;
                ShortTag shortTag = (ShortTag)tag2;
                {
                    short s;
                    short var35 = s = shortTag.value();
                    u = outOps.createShort(var35);
                    return u;
                }
            }
            case 3: {
                U u;
                IntTag intTag = (IntTag)tag2;
                {
                    int n2;
                    int var36 = n2 = intTag.value();
                    u = outOps.createInt(var36);
                    return u;
                }
            }
            case 4: {
                U u;
                LongTag longTag = (LongTag)tag2;
                {
                    long l;
                    long var37 = l = longTag.value();
                    u = outOps.createLong(var37);
                    return u;
                }
            }
            case 5: {
                U u;
                FloatTag floatTag = (FloatTag)tag2;
                {
                    float f;
                    float var38 = f = floatTag.value();
                    u = outOps.createFloat(var38);
                    return u;
                }
            }
            case 6: {
                U u;
                DoubleTag doubleTag = (DoubleTag)tag2;
                {
                    double d;
                    double var39 = d = doubleTag.value();
                    u = outOps.createDouble(var39);
                    return u;
                }
            }
            case 7: {
                ByteArrayTag byteArrayTag = (ByteArrayTag)tag2;
                U u = outOps.createByteList(ByteBuffer.wrap(byteArrayTag.getAsByteArray()));
                return u;
            }
            case 8: {
                U u;
                StringTag stringTag = (StringTag)tag2;
                {
                    String string;
                    String var40 = string = stringTag.value();
                    u = outOps.createString(var40);
                    return u;
                }
            }
            case 9: {
                ListTag listTag = (ListTag)tag2;
                U u = this.convertList(outOps, listTag);
                return u;
            }
            case 10: {
                CompoundTag compoundTag = (CompoundTag)tag2;
                U u = this.convertMap(outOps, compoundTag);
                return u;
            }
            case 11: {
                IntArrayTag intArrayTag = (IntArrayTag)tag2;
                U u = outOps.createIntList(Arrays.stream(intArrayTag.getAsIntArray()));
                return u;
            }
            case 12: {
                LongArrayTag longArrayTag = (LongArrayTag)tag2;
                U u = outOps.createLongList(Arrays.stream(longArrayTag.getAsLongArray()));
                return u;
            }
        }
        throw new MatchException(null, null);
    }

    @Override
    public DataResult<Number> getNumberValue(Tag input) {
        return input.asNumber().map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Not a number"));
    }

    @Override
    public Tag createNumeric(Number i) {
        return DoubleTag.valueOf(i.doubleValue());
    }

    @Override
    public Tag createByte(byte value) {
        return ByteTag.valueOf(value);
    }

    @Override
    public Tag createShort(short value) {
        return ShortTag.valueOf(value);
    }

    @Override
    public Tag createInt(int value) {
        return IntTag.valueOf(value);
    }

    @Override
    public Tag createLong(long value) {
        return LongTag.valueOf(value);
    }

    @Override
    public Tag createFloat(float value) {
        return FloatTag.valueOf(value);
    }

    @Override
    public Tag createDouble(double value) {
        return DoubleTag.valueOf(value);
    }

    @Override
    public Tag createBoolean(boolean value) {
        return ByteTag.valueOf(value);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public DataResult<String> getStringValue(Tag input) {
        String var4;
        DataResult<String> dataResult;
        if (!(input instanceof StringTag)) {
            dataResult = DataResult.error(() -> "Not a string");
            return dataResult;
        }
        StringTag stringTag = (StringTag)input;
        try {
            String string;
            var4 = string = stringTag.value();
        }
        catch (Throwable throwable) {
            throw new MatchException(throwable.toString(), throwable);
        }
        dataResult = DataResult.success(var4);
        return dataResult;
    }

    @Override
    public Tag createString(String value) {
        return StringTag.valueOf(value);
    }

    @Override
    public DataResult<Tag> mergeToList(Tag list, Tag value) {
        return NbtOps.createCollector(list).map(listCollector -> DataResult.success(listCollector.accept(value).result())).orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + String.valueOf(list), list));
    }

    @Override
    public DataResult<Tag> mergeToList(Tag list, List<Tag> value) {
        return NbtOps.createCollector(list).map(listCollector -> DataResult.success(listCollector.acceptAll(value).result())).orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + String.valueOf(list), list));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public DataResult<Tag> mergeToMap(Tag map, Tag key, Tag value) {
        CompoundTag compoundTag;
        String compoundTag2;
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(map), map);
        }
        if (!(key instanceof StringTag)) return DataResult.error(() -> "key is not a string: " + String.valueOf(key), map);
        StringTag stringTag = (StringTag)key;
        try {
            String string;
            String var10;
            compoundTag2 = var10 = (string = stringTag.value());
        }
        catch (Throwable throwable) {
            throw new MatchException(throwable.toString(), throwable);
        }
        if (map instanceof CompoundTag) {
            CompoundTag compoundTagx = (CompoundTag)map;
            compoundTag = compoundTagx.shallowCopy();
        } else {
            compoundTag = new CompoundTag();
        }
        CompoundTag compoundTag1 = compoundTag;
        compoundTag1.put(compoundTag2, value);
        return DataResult.success(compoundTag1);
    }

    @Override
    public DataResult<Tag> mergeToMap(Tag map, MapLike<Tag> values) {
        CompoundTag compoundTag;
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(map), map);
        }
        Iterator iterator = values.entries().iterator();
        if (!iterator.hasNext()) {
            return map == this.empty() ? DataResult.success(this.emptyMap()) : DataResult.success(map);
        }
        if (map instanceof CompoundTag) {
            CompoundTag compoundTag2 = (CompoundTag)map;
            compoundTag = compoundTag2.shallowCopy();
        } else {
            compoundTag = new CompoundTag();
        }
        CompoundTag compoundTag1 = compoundTag;
        ArrayList list = new ArrayList();
        iterator.forEachRemaining(pair -> {
            Tag tag = (Tag)pair.getFirst();
            if (!(tag instanceof StringTag)) {
                list.add(tag);
                return;
            }
            StringTag $b$0 = (StringTag)tag;
            try {
                String patt1$temp;
                String string = patt1$temp = $b$0.value();
                compoundTag1.put(string, (Tag)pair.getSecond());
                return;
            }
            catch (Throwable throwable) {
                throw new MatchException(throwable.toString(), throwable);
            }
        });
        return !list.isEmpty() ? DataResult.error(() -> "some keys are not strings: " + String.valueOf(list), compoundTag1) : DataResult.success(compoundTag1);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public DataResult<Tag> mergeToMap(Tag tag, Map<Tag, Tag> map) {
        DataResult<Tag> dataResult;
        CompoundTag compoundTag;
        if (!(tag instanceof CompoundTag) && !(tag instanceof EndTag)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(tag), tag);
        }
        if (map.isEmpty()) {
            DataResult<Tag> dataResult2;
            if (tag == this.empty()) {
                dataResult2 = DataResult.success(this.emptyMap());
                return dataResult2;
            }
            dataResult2 = DataResult.success(tag);
            return dataResult2;
        }
        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag2 = (CompoundTag)tag;
            compoundTag = compoundTag2.shallowCopy();
        } else {
            compoundTag = new CompoundTag();
        }
        CompoundTag compoundTag1 = compoundTag;
        ArrayList<Tag> list = new ArrayList<Tag>();
        for (Map.Entry<Tag, Tag> entry : map.entrySet()) {
            Tag tag1 = entry.getKey();
            if (tag1 instanceof StringTag) {
                StringTag stringTag = (StringTag)tag1;
                try {
                    String string;
                    String var10 = string = stringTag.value();
                    compoundTag1.put(var10, entry.getValue());
                    continue;
                }
                catch (Throwable throwable) {
                    throw new MatchException(throwable.toString(), throwable);
                }
            }
            list.add(tag1);
        }
        if (!list.isEmpty()) {
            dataResult = DataResult.error(() -> "some keys are not strings: " + String.valueOf(list), compoundTag1);
            return dataResult;
        }
        dataResult = DataResult.success(compoundTag1);
        return dataResult;
    }

    @Override
    public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(Tag input) {
        DataResult<Stream<Pair<Tag, Tag>>> dataResult;
        if (input instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag)input;
            dataResult = DataResult.success(compoundTag.entrySet().stream().map(entry -> Pair.of(this.createString((String)entry.getKey()), (Tag)entry.getValue())));
        } else {
            dataResult = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return dataResult;
    }

    @Override
    public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(Tag input) {
        DataResult<Consumer<BiConsumer<Tag, Tag>>> dataResult;
        if (input instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag)input;
            dataResult = DataResult.success(biConsumer -> {
                for (Map.Entry<String, Tag> entry : compoundTag.entrySet()) {
                    biConsumer.accept(this.createString(entry.getKey()), entry.getValue());
                }
            });
        } else {
            dataResult = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return dataResult;
    }

    @Override
    public DataResult<MapLike<Tag>> getMap(Tag input) {
        DataResult<MapLike<Tag>> dataResult;
        if (input instanceof CompoundTag) {
            final CompoundTag compoundTag = (CompoundTag)input;
            dataResult = DataResult.success(new MapLike<Tag>(){
                private static transient /* synthetic */ String ZTpovczrYT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                /*
                 * Enabled force condition propagation
                 * Lifted jumps to return sites
                 */
                @Override
                public @Nullable Tag get(Tag tag) {
                    if (!(tag instanceof StringTag)) throw new UnsupportedOperationException("Cannot get map entry with non-string key: " + String.valueOf(tag));
                    StringTag stringTag = (StringTag)tag;
                    try {
                        String string;
                        String var4 = string = stringTag.value();
                        return compoundTag.get(var4);
                    }
                    catch (Throwable throwable) {
                        throw new MatchException(throwable.toString(), throwable);
                    }
                }

                @Override
                public @Nullable Tag get(String string) {
                    return compoundTag.get(string);
                }

                @Override
                public Stream<Pair<Tag, Tag>> entries() {
                    return compoundTag.entrySet().stream().map(entry -> Pair.of(NbtOps.this.createString((String)entry.getKey()), (Tag)entry.getValue()));
                }

                public String toString() {
                    return "MapLike[" + String.valueOf(compoundTag) + "]";
                }
            });
        } else {
            dataResult = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return dataResult;
    }

    @Override
    public Tag createMap(Stream<Pair<Tag, Tag>> map) {
        CompoundTag compoundTag = new CompoundTag();
        map.forEach(pair -> {
            Tag tag = (Tag)pair.getFirst();
            Tag tag1 = (Tag)pair.getSecond();
            if (!(tag instanceof StringTag)) throw new UnsupportedOperationException("Cannot create map with non-string key: " + String.valueOf(tag));
            StringTag $b$0 = (StringTag)tag;
            try {
                String patt1$temp;
                String string = patt1$temp = $b$0.value();
                compoundTag.put(string, tag1);
            }
            catch (Throwable throwable) {
                throw new MatchException(throwable.toString(), throwable);
            }
        });
        return compoundTag;
    }

    @Override
    public DataResult<Stream<Tag>> getStream(Tag input) {
        DataResult<Stream<Tag>> dataResult;
        if (input instanceof CollectionTag) {
            CollectionTag collectionTag = (CollectionTag)input;
            dataResult = DataResult.success(collectionTag.stream());
        } else {
            dataResult = DataResult.error(() -> "Not a list");
        }
        return dataResult;
    }

    @Override
    public DataResult<Consumer<Consumer<Tag>>> getList(Tag input) {
        DataResult<Consumer<Consumer<Tag>>> dataResult;
        if (input instanceof CollectionTag) {
            CollectionTag collectionTag = (CollectionTag)input;
            dataResult = DataResult.success(collectionTag::forEach);
        } else {
            dataResult = DataResult.error(() -> "Not a list: " + String.valueOf(input));
        }
        return dataResult;
    }

    @Override
    public DataResult<ByteBuffer> getByteBuffer(Tag input) {
        DataResult<ByteBuffer> dataResult;
        if (input instanceof ByteArrayTag) {
            ByteArrayTag byteArrayTag = (ByteArrayTag)input;
            dataResult = DataResult.success(ByteBuffer.wrap(byteArrayTag.getAsByteArray()));
        } else {
            dataResult = DynamicOps.super.getByteBuffer(input);
        }
        return dataResult;
    }

    @Override
    public Tag createByteList(ByteBuffer input) {
        ByteBuffer byteBuffer = input.duplicate().clear();
        byte[] bytes = new byte[input.capacity()];
        byteBuffer.get(0, bytes, 0, bytes.length);
        return new ByteArrayTag(bytes);
    }

    @Override
    public DataResult<IntStream> getIntStream(Tag input) {
        DataResult<IntStream> dataResult;
        if (input instanceof IntArrayTag) {
            IntArrayTag intArrayTag = (IntArrayTag)input;
            dataResult = DataResult.success(Arrays.stream(intArrayTag.getAsIntArray()));
        } else {
            dataResult = DynamicOps.super.getIntStream(input);
        }
        return dataResult;
    }

    @Override
    public Tag createIntList(IntStream input) {
        return new IntArrayTag(input.toArray());
    }

    @Override
    public DataResult<LongStream> getLongStream(Tag input) {
        DataResult<LongStream> dataResult;
        if (input instanceof LongArrayTag) {
            LongArrayTag longArrayTag = (LongArrayTag)input;
            dataResult = DataResult.success(Arrays.stream(longArrayTag.getAsLongArray()));
        } else {
            dataResult = DynamicOps.super.getLongStream(input);
        }
        return dataResult;
    }

    @Override
    public Tag createLongList(LongStream input) {
        return new LongArrayTag(input.toArray());
    }

    @Override
    public Tag createList(Stream<Tag> input) {
        return new ListTag(input.collect(Util.toMutableList()));
    }

    @Override
    public Tag remove(Tag input, String key) {
        if (input instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag)input;
            CompoundTag compoundTag1 = compoundTag.shallowCopy();
            compoundTag1.remove(key);
            return compoundTag1;
        }
        return input;
    }

    public String toString() {
        return "NBT";
    }

    @Override
    public RecordBuilder<Tag> mapBuilder() {
        return new NbtRecordBuilder(this);
    }

    private static Optional<ListCollector> createCollector(Tag value) {
        if (value instanceof EndTag) {
            return Optional.of(new GenericListCollector());
        }
        if (value instanceof CollectionTag) {
            CollectionTag collectionTag = (CollectionTag)value;
            if (collectionTag.isEmpty()) {
                return Optional.of(new GenericListCollector());
            }
            CollectionTag collectionTag2 = collectionTag;
            Objects.requireNonNull(collectionTag2);
            CollectionTag collectionTag3 = collectionTag2;
            int n = 0;
            return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{ListTag.class, ByteArrayTag.class, IntArrayTag.class, LongArrayTag.class}, (Object)collectionTag3, n)) {
                case 0 -> {
                    ListTag listTag = (ListTag)collectionTag3;
                    yield Optional.of(new GenericListCollector(listTag));
                }
                case 1 -> {
                    ByteArrayTag byteArrayTag = (ByteArrayTag)collectionTag3;
                    yield Optional.of(new ByteListCollector(byteArrayTag.getAsByteArray()));
                }
                case 2 -> {
                    IntArrayTag intArrayTag = (IntArrayTag)collectionTag3;
                    yield Optional.of(new IntListCollector(intArrayTag.getAsIntArray()));
                }
                case 3 -> {
                    LongArrayTag longArrayTag = (LongArrayTag)collectionTag3;
                    yield Optional.of(new LongListCollector(longArrayTag.getAsLongArray()));
                }
                default -> throw new MatchException(null, null);
            };
        }
        return Optional.empty();
    }

    class NbtRecordBuilder
    extends RecordBuilder.AbstractStringBuilder<Tag, CompoundTag> {
        private static transient /* synthetic */ String cgLhxNaylP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        protected NbtRecordBuilder(NbtOps this$0) {
            super(this$0);
        }

        @Override
        protected CompoundTag initBuilder() {
            return new CompoundTag();
        }

        @Override
        protected CompoundTag append(String key, Tag value, CompoundTag tag) {
            tag.put(key, value);
            return tag;
        }

        @Override
        protected DataResult<Tag> build(CompoundTag compoundTag, Tag tag) {
            if (tag == null || tag == EndTag.INSTANCE) {
                return DataResult.success(compoundTag);
            }
            if (!(tag instanceof CompoundTag)) {
                return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(tag), tag);
            }
            CompoundTag compoundTag1 = (CompoundTag)tag;
            CompoundTag compoundTag2 = compoundTag1.shallowCopy();
            for (Map.Entry<String, Tag> entry : compoundTag.entrySet()) {
                compoundTag2.put(entry.getKey(), entry.getValue());
            }
            return DataResult.success(compoundTag2);
        }
    }

    static class GenericListCollector
    implements ListCollector {
        private final ListTag result = new ListTag();
        private static transient /* synthetic */ String AgngINOoiZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        GenericListCollector() {
        }

        GenericListCollector(ListTag list) {
            this.result.addAll(list);
        }

        public GenericListCollector(IntArrayList list) {
            list.forEach(i -> this.result.add(IntTag.valueOf(i)));
        }

        public GenericListCollector(ByteArrayList list) {
            list.forEach(b -> this.result.add(ByteTag.valueOf(b)));
        }

        public GenericListCollector(LongArrayList list) {
            list.forEach(l -> this.result.add(LongTag.valueOf(l)));
        }

        @Override
        public ListCollector accept(Tag tag) {
            this.result.add(tag);
            return this;
        }

        @Override
        public Tag result() {
            return this.result;
        }
    }

    static class ByteListCollector
    implements ListCollector {
        private final ByteArrayList values = new ByteArrayList();
        private static transient /* synthetic */ String DfqRAPOYZY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ByteListCollector(byte[] values) {
            this.values.addElements(0, values);
        }

        @Override
        public ListCollector accept(Tag tag) {
            if (tag instanceof ByteTag) {
                ByteTag byteTag = (ByteTag)tag;
                this.values.add(byteTag.byteValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override
        public Tag result() {
            return new ByteArrayTag(this.values.toByteArray());
        }
    }

    static class IntListCollector
    implements ListCollector {
        private final IntArrayList values = new IntArrayList();
        private static transient /* synthetic */ String esazWvQFEB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public IntListCollector(int[] values) {
            this.values.addElements(0, values);
        }

        @Override
        public ListCollector accept(Tag tag) {
            if (tag instanceof IntTag) {
                IntTag intTag = (IntTag)tag;
                this.values.add(intTag.intValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override
        public Tag result() {
            return new IntArrayTag(this.values.toIntArray());
        }
    }

    static class LongListCollector
    implements ListCollector {
        private final LongArrayList values = new LongArrayList();
        private static transient /* synthetic */ String gjutzFNtsK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public LongListCollector(long[] values) {
            this.values.addElements(0, values);
        }

        @Override
        public ListCollector accept(Tag tag) {
            if (tag instanceof LongTag) {
                LongTag longTag = (LongTag)tag;
                this.values.add(longTag.longValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override
        public Tag result() {
            return new LongArrayTag(this.values.toLongArray());
        }
    }

    static interface ListCollector {
        public ListCollector accept(Tag var1);

        default public ListCollector acceptAll(Iterable<Tag> tags) {
            ListCollector listCollector = this;
            for (Tag tag : tags) {
                listCollector = listCollector.accept(tag);
            }
            return listCollector;
        }

        default public ListCollector acceptAll(Stream<Tag> tags) {
            return this.acceptAll(tags::iterator);
        }

        public Tag result();
    }
}

