// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import java.io.DataOutput;

record ShortTag(short value) implements NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 10;
    public static final TagType<ShortTag> TYPE;
    
    public static ShortTag valueOf(final short value) {
        return (value >= -128 && value <= 1024) ? Cache.cache[value + 128] : new ShortTag(value);
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeShort(this.value);
    }
    
    @Override
    public int sizeInBytes() {
        return 10;
    }
    
    @Override
    public byte getId() {
        return 2;
    }
    
    @Override
    public TagType<ShortTag> getType() {
        return ShortTag.TYPE;
    }
    
    @Override
    public ShortTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitShort(this);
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
        return (byte)(this.value & 0xFF);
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
        stringTagVisitor.visitShort(this);
        return stringTagVisitor.build();
    }
    
    static {
        TYPE = new TagType.StaticSize<ShortTag>() {
            @Override
            public ShortTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return ShortTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static short readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(10L);
                return input.readShort();
            }
            
            @Override
            public int size() {
                return 2;
            }
            
            @Override
            public String getName() {
                return "SHORT";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Short";
            }
        };
    }
    
    static class Cache
    {
        private static final int HIGH = 1024;
        private static final int LOW = -128;
        static final ShortTag[] cache;
        
        private Cache() {
        }
        
        static {
            cache = new ShortTag[1153];
            for (int i = 0; i < Cache.cache.length; ++i) {
                Cache.cache[i] = new ShortTag((short)(-128 + i));
            }
        }
    }
}
