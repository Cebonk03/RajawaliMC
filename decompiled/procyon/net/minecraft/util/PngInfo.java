// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.nio.ByteOrder;
import java.nio.ByteBuffer;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.HexFormat;

record PngInfo(int width, int height) {
    private static final HexFormat FORMAT;
    private static final long PNG_HEADER = -8552249625308161526L;
    private static final int IHDR_TYPE = 1229472850;
    private static final int IHDR_SIZE = 13;
    
    public static PngInfo fromStream(final InputStream stream) throws IOException {
        final DataInputStream dataInputStream = new DataInputStream(stream);
        final long _long = dataInputStream.readLong();
        if (_long != -8552249625308161526L) {
            throw new IOException("Bad PNG Signature: " + PngInfo.FORMAT.toHexDigits(_long));
        }
        final int _int = dataInputStream.readInt();
        if (_int != 13) {
            throw new IOException("Bad length for IHDR chunk: " + _int);
        }
        final int _int2 = dataInputStream.readInt();
        if (_int2 != 1229472850) {
            throw new IOException("Bad type for IHDR chunk: " + PngInfo.FORMAT.toHexDigits(_int2));
        }
        final int _int3 = dataInputStream.readInt();
        final int _int4 = dataInputStream.readInt();
        return new PngInfo(_int3, _int4);
    }
    
    public static PngInfo fromBytes(final byte[] bytes) throws IOException {
        return fromStream(new ByteArrayInputStream(bytes));
    }
    
    public static void validateHeader(final ByteBuffer buffer) throws IOException {
        final ByteOrder byteOrder = buffer.order();
        buffer.order(ByteOrder.BIG_ENDIAN);
        if (buffer.limit() < 16) {
            throw new IOException("PNG header missing");
        }
        if (buffer.getLong(0) != -8552249625308161526L) {
            throw new IOException("Bad PNG Signature");
        }
        if (buffer.getInt(8) != 13) {
            throw new IOException("Bad length for IHDR chunk!");
        }
        if (buffer.getInt(12) != 1229472850) {
            throw new IOException("Bad type for IHDR chunk!");
        }
        buffer.order(byteOrder);
    }
    
    static {
        FORMAT = HexFormat.of().withUpperCase().withPrefix("0x");
    }
}
