// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import com.google.common.base.Preconditions;
import java.io.DataInput;
import java.util.Optional;
import org.apache.commons.lang3.ArrayUtils;
import java.util.Arrays;
import java.io.IOException;
import java.io.DataOutput;

public final class ByteArrayTag implements CollectionTag
{
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<ByteArrayTag> TYPE;
    private byte[] data;
    
    public ByteArrayTag(final byte[] data) {
        this.data = data;
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeInt(this.data.length);
        output.write(this.data);
    }
    
    @Override
    public int sizeInBytes() {
        return 24 + 1 * this.data.length;
    }
    
    @Override
    public byte getId() {
        return 7;
    }
    
    @Override
    public TagType<ByteArrayTag> getType() {
        return ByteArrayTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitByteArray(this);
        return stringTagVisitor.build();
    }
    
    @Override
    public Tag copy() {
        final byte[] bytes = new byte[this.data.length];
        System.arraycopy(this.data, 0, bytes, 0, this.data.length);
        return new ByteArrayTag(bytes);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof ByteArrayTag && Arrays.equals(this.data, ((ByteArrayTag)other).data));
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(this.data);
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitByteArray(this);
    }
    
    public byte[] getAsByteArray() {
        return this.data;
    }
    
    @Override
    public int size() {
        return this.data.length;
    }
    
    @Override
    public ByteTag get(final int index) {
        return ByteTag.valueOf(this.data[index]);
    }
    
    @Override
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data[index] = numericTag.byteValue();
            return true;
        }
        return false;
    }
    
    @Override
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data = ArrayUtils.add(this.data, index, numericTag.byteValue());
            return true;
        }
        return false;
    }
    
    @Override
    public ByteTag remove(final int index) {
        final byte b = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return ByteTag.valueOf(b);
    }
    
    @Override
    public void clear() {
        this.data = new byte[0];
    }
    
    @Override
    public Optional<byte[]> asByteArray() {
        return Optional.of(this.data);
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
    
    static {
        TYPE = new TagType.VariableSize<ByteArrayTag>() {
            @Override
            public ByteArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return new ByteArrayTag(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static byte[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(24L);
                final int _int = input.readInt();
                Preconditions.checkArgument(_int < 16777216);
                accounter.accountBytes(1L, _int);
                final byte[] bytes = new byte[_int];
                input.readFully(bytes);
                return bytes;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                input.skipBytes(input.readInt() * 1);
            }
            
            @Override
            public String getName() {
                return "BYTE[]";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Byte_Array";
            }
        };
    }
}
