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

public final class IntArrayTag implements CollectionTag
{
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<IntArrayTag> TYPE;
    private int[] data;
    
    public IntArrayTag(final int[] data) {
        this.data = data;
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeInt(this.data.length);
        for (final int i : this.data) {
            output.writeInt(i);
        }
    }
    
    @Override
    public int sizeInBytes() {
        return 24 + 4 * this.data.length;
    }
    
    @Override
    public byte getId() {
        return 11;
    }
    
    @Override
    public TagType<IntArrayTag> getType() {
        return IntArrayTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitIntArray(this);
        return stringTagVisitor.build();
    }
    
    @Override
    public IntArrayTag copy() {
        final int[] ints = new int[this.data.length];
        System.arraycopy(this.data, 0, ints, 0, this.data.length);
        return new IntArrayTag(ints);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof IntArrayTag && Arrays.equals(this.data, ((IntArrayTag)other).data));
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(this.data);
    }
    
    public int[] getAsIntArray() {
        return this.data;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitIntArray(this);
    }
    
    @Override
    public int size() {
        return this.data.length;
    }
    
    @Override
    public IntTag get(final int index) {
        return IntTag.valueOf(this.data[index]);
    }
    
    @Override
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data[index] = numericTag.intValue();
            return true;
        }
        return false;
    }
    
    @Override
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof final NumericTag numericTag) {
            this.data = ArrayUtils.add(this.data, index, numericTag.intValue());
            return true;
        }
        return false;
    }
    
    @Override
    public IntTag remove(final int index) {
        final int i = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return IntTag.valueOf(i);
    }
    
    @Override
    public void clear() {
        this.data = new int[0];
    }
    
    @Override
    public Optional<int[]> asIntArray() {
        return Optional.of(this.data);
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
    
    static {
        TYPE = new TagType.VariableSize<IntArrayTag>() {
            @Override
            public IntArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return new IntArrayTag(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static int[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(24L);
                final int _int = input.readInt();
                Preconditions.checkArgument(_int < 16777216);
                accounter.accountBytes(4L, _int);
                final int[] ints = new int[_int];
                for (int i = 0; i < _int; ++i) {
                    ints[i] = input.readInt();
                }
                return ints;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                input.skipBytes(input.readInt() * 4);
            }
            
            @Override
            public String getName() {
                return "INT[]";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Int_Array";
            }
        };
    }
}
