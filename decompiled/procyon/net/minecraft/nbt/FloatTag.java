// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import net.minecraft.util.Mth;
import java.io.IOException;
import java.io.DataOutput;

record FloatTag(float value) implements NumericTag {
    private static final int SELF_SIZE_IN_BYTES = 12;
    public static final FloatTag ZERO;
    public static final TagType<FloatTag> TYPE;
    
    public static FloatTag valueOf(final float value) {
        return (value == 0.0f) ? FloatTag.ZERO : new FloatTag(value);
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
        output.writeFloat(this.value);
    }
    
    @Override
    public int sizeInBytes() {
        return 12;
    }
    
    @Override
    public byte getId() {
        return 5;
    }
    
    @Override
    public TagType<FloatTag> getType() {
        return FloatTag.TYPE;
    }
    
    @Override
    public FloatTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitFloat(this);
    }
    
    @Override
    public long longValue() {
        return (long)this.value;
    }
    
    @Override
    public int intValue() {
        return Mth.floor(this.value);
    }
    
    @Override
    public short shortValue() {
        return (short)(Mth.floor(this.value) & 0xFFFF);
    }
    
    @Override
    public byte byteValue() {
        return (byte)(Mth.floor(this.value) & 0xFF);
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
        stringTagVisitor.visitFloat(this);
        return stringTagVisitor.build();
    }
    
    static {
        ZERO = new FloatTag(0.0f);
        TYPE = new TagType.StaticSize<FloatTag>() {
            @Override
            public FloatTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return FloatTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static float readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
                accounter.accountBytes(12L);
                return input.readFloat();
            }
            
            @Override
            public int size() {
                return 4;
            }
            
            @Override
            public String getName() {
                return "FLOAT";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_Float";
            }
        };
    }
}
