// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.Optional;
import com.google.common.annotations.VisibleForTesting;
import java.io.IOException;
import java.util.Iterator;
import java.io.DataOutput;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.AbstractList;

public final class ListTag extends AbstractList<Tag> implements CollectionTag
{
    private static final String WRAPPER_MARKER = "";
    private static final int SELF_SIZE_IN_BYTES = 36;
    public static final TagType<ListTag> TYPE;
    private final List<Tag> list;
    
    public ListTag() {
        this(new ArrayList<Tag>());
    }
    
    public ListTag(final List<Tag> list) {
        this.list = list;
    }
    
    private static Tag tryUnwrap(final CompoundTag tag) {
        if (tag.size() == 1) {
            final Tag tag2 = tag.get("");
            if (tag2 != null) {
                return tag2;
            }
        }
        return tag;
    }
    
    private static boolean isWrapper(final CompoundTag tag) {
        return tag.size() == 1 && tag.contains("");
    }
    
    private static Tag wrapIfNeeded(final byte elementType, final Tag tag) {
        if (elementType != 10) {
            return tag;
        }
        if (tag instanceof final CompoundTag compoundTag) {
            if (!isWrapper(compoundTag)) {
                return compoundTag;
            }
        }
        return wrapElement(tag);
    }
    
    private static CompoundTag wrapElement(final Tag tag) {
        return new CompoundTag(Map.of("", tag));
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        final byte b = this.identifyRawElementType();
        output.writeByte(b);
        output.writeInt(this.list.size());
        for (final Tag tag : this.list) {
            wrapIfNeeded(b, tag).write(output);
        }
    }
    
    @VisibleForTesting
    public byte identifyRawElementType() {
        byte b = 0;
        for (final Tag tag : this.list) {
            final byte id = tag.getId();
            if (b == 0) {
                b = id;
            }
            else {
                if (b != id) {
                    return 10;
                }
                continue;
            }
        }
        return b;
    }
    
    public void addAndUnwrap(final Tag tag) {
        if (tag instanceof final CompoundTag compoundTag) {
            this.add(tryUnwrap(compoundTag));
        }
        else {
            this.add(tag);
        }
    }
    
    @Override
    public int sizeInBytes() {
        int i = 36;
        i += 4 * this.list.size();
        for (final Tag tag : this.list) {
            i += tag.sizeInBytes();
        }
        return i;
    }
    
    @Override
    public byte getId() {
        return 9;
    }
    
    @Override
    public TagType<ListTag> getType() {
        return ListTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitList(this);
        return stringTagVisitor.build();
    }
    
    @Override
    public Tag remove(final int index) {
        return this.list.remove(index);
    }
    
    @Override
    public boolean isEmpty() {
        return this.list.isEmpty();
    }
    
    public Optional<CompoundTag> getCompound(final int index) {
        final Tag nullable = this.getNullable(index);
        Optional<CompoundTag> optional;
        if (nullable instanceof final CompoundTag compoundTag) {
            optional = Optional.of(compoundTag);
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public CompoundTag getCompoundOrEmpty(final int index) {
        return this.getCompound(index).orElseGet(CompoundTag::new);
    }
    
    public Optional<ListTag> getList(final int index) {
        final Tag nullable = this.getNullable(index);
        Optional<ListTag> optional;
        if (nullable instanceof final ListTag listTag) {
            optional = Optional.of(listTag);
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public ListTag getListOrEmpty(final int index) {
        return this.getList(index).orElseGet(ListTag::new);
    }
    
    public Optional<Short> getShort(final int index) {
        return this.getOptional(index).flatMap((Function<? super Tag, ? extends Optional<? extends Short>>)Tag::asShort);
    }
    
    public short getShortOr(final int index, final short defaultValue) {
        final Tag nullable = this.getNullable(index);
        short shortValue;
        if (nullable instanceof final NumericTag numericTag) {
            shortValue = numericTag.shortValue();
        }
        else {
            shortValue = defaultValue;
        }
        return shortValue;
    }
    
    public Optional<Integer> getInt(final int index) {
        return this.getOptional(index).flatMap((Function<? super Tag, ? extends Optional<? extends Integer>>)Tag::asInt);
    }
    
    public int getIntOr(final int index, final int defaultValue) {
        final Tag nullable = this.getNullable(index);
        int intValue;
        if (nullable instanceof final NumericTag numericTag) {
            intValue = numericTag.intValue();
        }
        else {
            intValue = defaultValue;
        }
        return intValue;
    }
    
    public Optional<int[]> getIntArray(final int index) {
        final Tag nullable = this.getNullable(index);
        Optional<int[]> optional;
        if (nullable instanceof final IntArrayTag intArrayTag) {
            optional = Optional.of(intArrayTag.getAsIntArray());
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public Optional<long[]> getLongArray(final int index) {
        final Tag nullable = this.getNullable(index);
        Optional<long[]> optional;
        if (nullable instanceof final LongArrayTag longArrayTag) {
            optional = Optional.of(longArrayTag.getAsLongArray());
        }
        else {
            optional = Optional.empty();
        }
        return optional;
    }
    
    public Optional<Double> getDouble(final int index) {
        return this.getOptional(index).flatMap((Function<? super Tag, ? extends Optional<? extends Double>>)Tag::asDouble);
    }
    
    public double getDoubleOr(final int index, final double defaultValue) {
        final Tag nullable = this.getNullable(index);
        double doubleValue;
        if (nullable instanceof final NumericTag numericTag) {
            doubleValue = numericTag.doubleValue();
        }
        else {
            doubleValue = defaultValue;
        }
        return doubleValue;
    }
    
    public Optional<Float> getFloat(final int index) {
        return this.getOptional(index).flatMap((Function<? super Tag, ? extends Optional<? extends Float>>)Tag::asFloat);
    }
    
    public float getFloatOr(final int index, final float defaultValue) {
        final Tag nullable = this.getNullable(index);
        float floatValue;
        if (nullable instanceof final NumericTag numericTag) {
            floatValue = numericTag.floatValue();
        }
        else {
            floatValue = defaultValue;
        }
        return floatValue;
    }
    
    public Optional<String> getString(final int index) {
        return this.getOptional(index).flatMap((Function<? super Tag, ? extends Optional<? extends String>>)Tag::asString);
    }
    
    public String getStringOr(final int index, final String defaultValue) {
        final Tag nullable = this.getNullable(index);
        Label_0036: {
            if (!(nullable instanceof StringTag)) {
                break Label_0036;
            }
            final StringTag stringTag = (StringTag)nullable;
            try {
                String value;
                final String var8 = value = stringTag.value();
                return value;
                value = defaultValue;
                return value;
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    private Tag getNullable(final int index) {
        return (index >= 0 && index < this.list.size()) ? this.list.get(index) : null;
    }
    
    private Optional<Tag> getOptional(final int index) {
        return Optional.ofNullable(this.getNullable(index));
    }
    
    @Override
    public int size() {
        return this.list.size();
    }
    
    @Override
    public Tag get(final int index) {
        return this.list.get(index);
    }
    
    @Override
    public Tag set(final int i, final Tag tag) {
        return this.list.set(i, tag);
    }
    
    @Override
    public void add(final int i, final Tag tag) {
        this.list.add(i, tag);
    }
    
    @Override
    public boolean setTag(final int index, final Tag tag) {
        this.list.set(index, tag);
        return true;
    }
    
    @Override
    public boolean addTag(final int index, final Tag tag) {
        this.list.add(index, tag);
        return true;
    }
    
    @Override
    public ListTag copy() {
        final List<Tag> list = new ArrayList<Tag>(this.list.size());
        for (final Tag tag : this.list) {
            list.add(tag.copy());
        }
        return new ListTag(list);
    }
    
    @Override
    public Optional<ListTag> asList() {
        return Optional.of(this);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof ListTag && Objects.equals(this.list, ((ListTag)other).list));
    }
    
    @Override
    public int hashCode() {
        return this.list.hashCode();
    }
    
    @Override
    public Stream<Tag> stream() {
        return super.stream();
    }
    
    public Stream<CompoundTag> compoundStream() {
        return this.stream().mapMulti((tag, consumer) -> {
            if (tag instanceof final CompoundTag compoundTag) {
                consumer.accept(compoundTag);
            }
        });
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitList(this);
    }
    
    @Override
    public void clear() {
        this.list.clear();
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        final byte b = this.identifyRawElementType();
        switch (visitor.visitList(TagTypes.getType(b), this.list.size())) {
            case HALT: {
                return StreamTagVisitor.ValueResult.HALT;
            }
            case BREAK: {
                return visitor.visitContainerEnd();
            }
            default: {
                int i = 0;
                while (i < this.list.size()) {
                    final Tag tag = wrapIfNeeded(b, this.list.get(i));
                    Label_0211: {
                        switch (visitor.visitElement(tag.getType(), i)) {
                            case HALT: {
                                return StreamTagVisitor.ValueResult.HALT;
                            }
                            case BREAK: {
                                return visitor.visitContainerEnd();
                            }
                            default: {
                                switch (tag.accept(visitor)) {
                                    case HALT: {
                                        return StreamTagVisitor.ValueResult.HALT;
                                    }
                                    case BREAK: {
                                        return visitor.visitContainerEnd();
                                    }
                                    default: {
                                        break Label_0211;
                                    }
                                }
                                break;
                            }
                            case SKIP: {
                                ++i;
                                continue;
                            }
                        }
                    }
                }
                return visitor.visitContainerEnd();
            }
        }
    }
    
    static {
        TYPE = new TagType.VariableSize<ListTag>() {
            @Override
            public ListTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                ListTag var3;
                try {
                    var3 = loadList(input, accounter);
                }
                finally {
                    accounter.popDepth();
                }
                return var3;
            }
            
            private static ListTag loadList(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(36L);
                final byte _byte = input.readByte();
                final int listCount = readListCount(input);
                if (_byte == 0 && listCount > 0) {
                    throw new NbtFormatException("Missing type on ListTag");
                }
                accounter.accountBytes(4L, listCount);
                final TagType<?> type = TagTypes.getType(_byte);
                final ListTag listTag = new ListTag(new ArrayList<Tag>(listCount));
                for (int i = 0; i < listCount; ++i) {
                    listTag.addAndUnwrap((Tag)type.load(input, accounter));
                }
                return listTag;
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                StreamTagVisitor.ValueResult var4;
                try {
                    var4 = parseList(input, visitor, accounter);
                }
                finally {
                    accounter.popDepth();
                }
                return var4;
            }
            
            private static StreamTagVisitor.ValueResult parseList(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(36L);
                final TagType<?> type = TagTypes.getType(input.readByte());
                final int listCount = readListCount(input);
                switch (visitor.visitList(type, listCount)) {
                    case HALT: {
                        return StreamTagVisitor.ValueResult.HALT;
                    }
                    case BREAK: {
                        type.skip(input, listCount, accounter);
                        return visitor.visitContainerEnd();
                    }
                    default: {
                        accounter.accountBytes(4L, listCount);
                        int i = 0;
                    Label_0226:
                        for (i = 0; i < listCount; ++i) {
                            switch (visitor.visitElement(type, i)) {
                                case HALT: {
                                    return StreamTagVisitor.ValueResult.HALT;
                                }
                                case BREAK: {
                                    type.skip(input, accounter);
                                    break Label_0226;
                                }
                                case SKIP: {
                                    type.skip(input, accounter);
                                    break;
                                }
                                default: {
                                    switch (type.parse(input, visitor, accounter)) {
                                        case HALT: {
                                            return StreamTagVisitor.ValueResult.HALT;
                                        }
                                        case BREAK: {
                                            break Label_0226;
                                        }
                                        default: {
                                            continue;
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                        final int i2 = listCount - 1 - i;
                        if (i2 > 0) {
                            type.skip(input, i2, accounter);
                        }
                        return visitor.visitContainerEnd();
                    }
                }
            }
            
            private static int readListCount(final DataInput dataInput) throws IOException {
                final int _int = dataInput.readInt();
                if (_int < 0) {
                    throw new NbtFormatException("ListTag length cannot be negative: " + _int);
                }
                return _int;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.pushDepth();
                try {
                    final TagType<?> type = TagTypes.getType(input.readByte());
                    final int _int = input.readInt();
                    type.skip(input, _int, accounter);
                }
                finally {
                    accounter.popDepth();
                }
            }
            
            @Override
            public String getName() {
                return "LIST";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_List";
            }
        };
    }
}
