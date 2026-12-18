// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.SuppressForbidden;
import java.io.IOException;
import java.io.DataOutput;

public class DelegateDataOutput implements DataOutput
{
    private final DataOutput parent;
    
    public DelegateDataOutput(final DataOutput parent) {
        this.parent = parent;
    }
    
    @Override
    public void write(final int value) throws IOException {
        this.parent.write(value);
    }
    
    @Override
    public void write(final byte[] data) throws IOException {
        this.parent.write(data);
    }
    
    @Override
    public void write(final byte[] data, final int offset, final int length) throws IOException {
        this.parent.write(data, offset, length);
    }
    
    @Override
    public void writeBoolean(final boolean value) throws IOException {
        this.parent.writeBoolean(value);
    }
    
    @Override
    public void writeByte(final int value) throws IOException {
        this.parent.writeByte(value);
    }
    
    @Override
    public void writeShort(final int value) throws IOException {
        this.parent.writeShort(value);
    }
    
    @Override
    public void writeChar(final int value) throws IOException {
        this.parent.writeChar(value);
    }
    
    @Override
    public void writeInt(final int value) throws IOException {
        this.parent.writeInt(value);
    }
    
    @Override
    public void writeLong(final long value) throws IOException {
        this.parent.writeLong(value);
    }
    
    @Override
    public void writeFloat(final float value) throws IOException {
        this.parent.writeFloat(value);
    }
    
    @Override
    public void writeDouble(final double value) throws IOException {
        this.parent.writeDouble(value);
    }
    
    @SuppressForbidden(reason = "Delegation is not use")
    @Override
    public void writeBytes(final String value) throws IOException {
        this.parent.writeBytes(value);
    }
    
    @Override
    public void writeChars(final String value) throws IOException {
        this.parent.writeChars(value);
    }
    
    @Override
    public void writeUTF(final String value) throws IOException {
        this.parent.writeUTF(value);
    }
}
