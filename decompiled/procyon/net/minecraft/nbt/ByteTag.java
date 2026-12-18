// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import java.io.DataOutput;

record ByteTag(byte value) implements NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 9;
    public static final TagType<ByteTag> TYPE;
    public static final ByteTag ZERO;
    public static final ByteTag ONE;
    
    public static ByteTag valueOf(final byte value) {
        return Cache.cache[128 + value];
    }
    
    public static ByteTag valueOf(final boolean value) {
        return value ? ByteTag.ONE : ByteTag.ZERO;
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeByte(this.value);
    }
    
    @Override
    public int sizeInBytes() {
        return 9;
    }
    
    @Override
    public byte getId() {
        return 1;
    }
    
    @Override
    public TagType<ByteTag> getType() {
        return ByteTag.TYPE;
    }
    
    @Override
    public ByteTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitByte(this);
    }
    
    @Override
    public long longValue() {
        return this.value;
    }
    
    @Override
    public int intValue() {
        return this.value;
    }
    
    @Override
    public short shortValue() {
        return this.value;
    }
    
    @Override
    public byte byteValue() {
        return this.value;
    }
    
    @Override
    public double doubleValue() {
        return this.value;
    }
    
    @Override
    public float floatValue() {
        return this.value;
    }
    
    @Override
    public Number box() {
        return this.value;
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.value);
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitByte(this);
        return stringTagVisitor.build();
    }
    
    static {
        TYPE = new TagType.StaticSize<ByteTag>() {
            @Override
            public ByteTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return ByteTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static byte readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(9L);
                return input.readByte();
            }
            
            @Override
            public int size() {
                return 1;
            }
            
            @Override
            public String getName() {
                return "BYTE";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Byte";
            }
        };
        ZERO = valueOf((byte)0);
        ONE = valueOf((byte)1);
    }
    
    static class Cache
    {
        static final ByteTag[] cache;
        
        private Cache() {
        }
        
        static {
            cache = new ByteTag[256];
            for (int i = 0; i < Cache.cache.length; ++i) {
                Cache.cache[i] = new ByteTag((byte)(i - 128));
            }
        }
    }
}
