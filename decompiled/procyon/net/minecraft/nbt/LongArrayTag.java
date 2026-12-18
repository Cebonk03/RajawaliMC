// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.util.Optional;
import org.apache.commons.lang3.ArrayUtils;
import java.util.Arrays;
import java.io.IOException;
import java.io.DataOutput;

public final class LongArrayTag implements CollectionTag
{
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<LongArrayTag> TYPE;
    private long[] data;
    
    public LongArrayTag(final long[] data) {
        this.data = data;
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeInt(this.data.length);
        for (final long l : this.data) {
            output.writeLong(l);
        }
    }
    
    @Override
    public int sizeInBytes() {
        return 24 + 8 * this.data.length;
    }
    
    @Override
    public byte getId() {
        return 12;
    }
    
    @Override
    public TagType<LongArrayTag> getType() {
        return LongArrayTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitLongArray(this);
        return stringTagVisitor.build();
    }
    
    @Override
    public LongArrayTag copy() {
        final long[] longs = new long[this.data.length];
        System.arraycopy(this.data, 0, longs, 0, this.data.length);
        return new LongArrayTag(longs);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof LongArrayTag && Arrays.equals(this.data, ((LongArrayTag)other).data));
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(this.data);
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitLongArray(this);
    }
    
    public long[] getAsLongArray() {
        return this.data;
    }
    
    @Override
    public int size() {
        return this.data.length;
    }
    
    @Override
    public LongTag get(final int index) {
        return LongTag.valueOf(this.data[index]);
    }
    
    @Override
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data[index] = numericTag.longValue();
            return true;
        }
        return false;
    }
    
    @Override
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data = ArrayUtils.add(this.data, index, numericTag.longValue());
            return true;
        }
        return false;
    }
    
    @Override
    public LongTag remove(final int index) {
        final long l = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return LongTag.valueOf(l);
    }
    
    @Override
    public void clear() {
        this.data = new long[0];
    }
    
    @Override
    public Optional<long[]> asLongArray() {
        return Optional.of(this.data);
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
    
    static {
        TYPE = new TagType.VariableSize<LongArrayTag>() {
            @Override
            public LongArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return new LongArrayTag(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static long[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(24L);
                final int _int = input.readInt();
                accounter.accountBytes(8L, _int);
                final long[] longs = new long[_int];
                for (int i = 0; i < _int; ++i) {
                    longs[i] = input.readLong();
                }
                return longs;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                input.skipBytes(input.readInt() * 8);
            }
            
            @Override
            public String getName() {
                return "LONG[]";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Long_Array";
            }
        };
    }
}
