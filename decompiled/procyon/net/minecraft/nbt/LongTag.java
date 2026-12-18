// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import java.io.DataOutput;

record LongTag(long value) implements NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 16;
    public static final TagType<LongTag> TYPE;
    
    public static LongTag valueOf(final long value) {
        return (value >= -128L && value <= 1024L) ? Cache.cache[(int)value + 128] : new LongTag(value);
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeLong(this.value);
    }
    
    @Override
    public int sizeInBytes() {
        return 16;
    }
    
    @Override
    public byte getId() {
        return 4;
    }
    
    @Override
    public TagType<LongTag> getType() {
        return LongTag.TYPE;
    }
    
    @Override
    public LongTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitLong(this);
    }
    
    @Override
    public long longValue() {
        return this.value;
    }
    
    @Override
    public int intValue() {
        return (int)(this.value & -1L);
    }
    
    @Override
    public short shortValue() {
        return (short)(this.value & 0xFFFFL);
    }
    
    @Override
    public byte byteValue() {
        return (byte)(this.value & 0xFFL);
    }
    
    @Override
    public double doubleValue() {
        return (double)this.value;
    }
    
    @Override
    public float floatValue() {
        return (float)this.value;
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
        stringTagVisitor.visitLong(this);
        return stringTagVisitor.build();
    }
    
    static {
        TYPE = new TagType.StaticSize<LongTag>() {
            @Override
            public LongTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return LongTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static long readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(16L);
                return input.readLong();
            }
            
            @Override
            public int size() {
                return 8;
            }
            
            @Override
            public String getName() {
                return "LONG";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Long";
            }
        };
    }
    
    static class Cache
    {
        private static final int HIGH = 1024;
        private static final int LOW = -128;
        static final LongTag[] cache;
        
        private Cache() {
        }
        
        static {
            cache = new LongTag[1153];
            for (int i = 0; i < Cache.cache.length; ++i) {
                Cache.cache[i] = new LongTag(-128 + i);
            }
        }
    }
}
