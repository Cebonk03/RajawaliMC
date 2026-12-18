// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.io;

import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import it.unimi.dsi.fastutil.bytes.ByteArrays;
import java.io.ObjectOutput;

public class FastByteArrayOutputStream extends MeasurableOutputStream implements RepositionableStream, ObjectOutput
{
    public static final int DEFAULT_INITIAL_CAPACITY = 16;
    public byte[] array;
    public int length;
    protected int position;
    
    public FastByteArrayOutputStream() {
        this(16);
    }
    
    public FastByteArrayOutputStream(final int initialCapacity) {
        this.array = new byte[initialCapacity];
    }
    
    public FastByteArrayOutputStream(final byte[] a) {
        this.array = a;
    }
    
    public void reset() {
        this.length = 0;
        this.position = 0;
    }
    
    public void trim() {
        this.array = ByteArrays.trim(this.array, this.length);
    }
    
    @Override
    public void write(final int b) {
        if (this.position >= this.array.length) {
            this.array = ByteArrays.grow(this.array, this.position + 1, this.length);
        }
        this.array[this.position++] = (byte)b;
        if (this.length < this.position) {
            this.length = this.position;
        }
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) {
        ByteArrays.ensureOffsetLength(b, off, len);
        if (this.position + len > this.array.length) {
            this.array = ByteArrays.grow(this.array, this.position + len, this.position);
        }
        System.arraycopy(b, off, this.array, this.position, len);
        if (this.position + len > this.length) {
            final int n = this.position + len;
            this.position = n;
            this.length = n;
        }
    }
    
    @Override
    public void position(final long newPosition) {
        if (newPosition > 2147483647L) {
            throw new IllegalArgumentException("Position too large: " + newPosition);
        }
        this.position = (int)newPosition;
    }
    
    @Override
    public long position() {
        return this.position;
    }
    
    @Override
    public long length() {
        return this.length;
    }
    
    public byte[] toByteArray() {
        return ByteArrays.copy(this.array, 0, this.length);
    }
    
    @Override
    public void close() {
    }
    
    @Override
    public void write(final byte[] b) {
        this.write(b, 0, b.length);
    }
    
    public String toString(final Charset charset) {
        return new String(this.array, 0, this.length, charset);
    }
    
    public synchronized void writeTo(final OutputStream out) throws IOException {
        out.write(this.array, 0, this.length);
    }
    
    @Override
    public void writeBoolean(final boolean v) {
        this.write(v ? 1 : 0);
    }
    
    @Override
    public void writeByte(final int v) {
        this.write(v);
    }
    
    @Override
    public void writeShort(final int v) {
        this.write(v >> 8);
        this.write(v);
    }
    
    @Override
    public void writeChar(final int v) {
        this.write(v >> 8);
        this.write(v);
    }
    
    @Override
    public void writeInt(final int v) {
        this.write(v >> 24);
        this.write(v >> 16);
        this.write(v >> 8);
        this.write(v);
    }
    
    @Override
    public void writeLong(final long v) {
        this.writeInt((int)(v >> 32));
        this.writeInt((int)v);
    }
    
    @Override
    public void writeFloat(final float v) {
        this.writeInt(Float.floatToIntBits(v));
    }
    
    @Override
    public void writeDouble(final double v) {
        this.writeLong(Double.doubleToLongBits(v));
    }
    
    @Deprecated
    @Override
    public void writeBytes(final String s) {
        for (int i = 0, len = s.length(); i < len; ++i) {
            this.write((byte)s.charAt(i));
        }
    }
    
    @Override
    public void writeChars(final String s) {
        for (int i = 0, len = s.length(); i < len; ++i) {
            final int v = s.charAt(i);
            this.writeChar(v);
        }
    }
    
    @Override
    public void writeUTF(final String s) {
        final int savePos = this.position;
        this.writeShort(0);
        for (int i = 0, len = s.length(); i < len; ++i) {
            this.writeUtf8Char(s.charAt(i));
            if (this.position - savePos > 65537) {
                final int n = savePos;
                this.position = n;
                this.length = n;
                throw new IllegalArgumentException(String.format("UTF encoded string too long: %d: %s", s.length(), s.substring(0, 99)));
            }
        }
        final int len2 = this.position - savePos - 2;
        this.array[savePos] = (byte)(len2 >> 8);
        this.array[savePos + 1] = (byte)len2;
    }
    
    public int writeUtf8Char(final char c) {
        if (c != '\0' && c < '\u0080') {
            this.write(c);
            return 1;
        }
        if (c >= '\u0800') {
            this.write(0xE0 | (c >> 12 & 0xF));
            this.write(0x80 | (c >> 6 & 0x3F));
            this.write(0x80 | (c & '?'));
            return 3;
        }
        this.write(0xC0 | (c >> 6 & 0x1F));
        this.write(0x80 | (c & '?'));
        return 2;
    }
    
    @Override
    public void writeObject(final Object obj) throws IOException {
        try (final ObjectOutputStream oout = new ObjectOutputStream(this)) {
            oout.writeObject(obj);
            oout.flush();
        }
    }
}
