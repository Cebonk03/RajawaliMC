// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import java.io.DataOutput;

record IntTag(int value) implements NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 12;
    public static final TagType<IntTag> TYPE;
    
    public static IntTag valueOf(final int value) {
        return (value >= -128 && value <= 1024) ? Cache.cache[value + 128] : new IntTag(value);
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeInt(this.value);
    }
    
    @Override
    public int sizeInBytes() {
        return 12;
    }
    
    @Override
    public byte getId() {
        return 3;
    }
    
    @Override
    public TagType<IntTag> getType() {
        return IntTag.TYPE;
    }
    
    @Override
    public IntTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitInt(this);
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
        return (short)(this.value & 0xFFFF);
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
        stringTagVisitor.visitInt(this);
        return stringTagVisitor.build();
    }
    
    static {
        TYPE = new TagType.StaticSize<IntTag>() {
            @Override
            public IntTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return IntTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static int readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(12L);
                return input.readInt();
            }
            
            @Override
            public int size() {
                return 4;
            }
            
            @Override
            public String getName() {
                return "INT";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Int";
            }
        };
    }
    
    static class Cache
    {
        private static final int HIGH = 1024;
        private static final int LOW = -128;
        static final IntTag[] cache;
        
        private Cache() {
        }
        
        static {
            cache = new IntTag[1153];
            for (int i = 0; i < Cache.cache.length; ++i) {
                Cache.cache[i] = new IntTag(-128 + i);
            }
        }
    }
}
