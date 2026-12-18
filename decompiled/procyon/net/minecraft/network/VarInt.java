// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.buffer.ByteBuf;

public class VarInt
{
    public static final int MAX_VARINT_SIZE = 5;
    private static final int DATA_BITS_MASK = 127;
    private static final int CONTINUATION_BIT_MASK = 128;
    private static final int DATA_BITS_PER_BYTE = 7;
    private static final int[] VARINT_EXACT_BYTE_LENGTHS;
    
    public static int getByteSize(final int data) {
        return VarInt.VARINT_EXACT_BYTE_LENGTHS[Integer.numberOfLeadingZeros(data)];
    }
    
    public static int getByteSizeOld(final int data) {
        for (int i = 1; i < 5; ++i) {
            if ((data & -1 << i * 7) == 0x0) {
                return i;
            }
        }
        return 5;
    }
    
    public static boolean hasContinuationBit(final byte data) {
        return (data & 0x80) == 0x80;
    }
    
    public static int read(final ByteBuf buffer) {
        int i = 0;
        int i2 = 0;
        byte _byte;
        do {
            _byte = buffer.readByte();
            i |= (_byte & 0x7F) << i2++ * 7;
            if (i2 > 5) {
                throw new RuntimeException("VarInt too big");
            }
        } while (hasContinuationBit(_byte));
        return i;
    }
    
    public static ByteBuf write(final ByteBuf buffer, final int value) {
        if ((value & 0xFFFFFF80) == 0x0) {
            buffer.writeByte(value);
        }
        else if ((value & 0xFFFFC000) == 0x0) {
            final int w = ((value & 0x7F) | 0x80) << 8 | value >>> 7;
            buffer.writeShort(w);
        }
        else {
            writeOld(buffer, value);
        }
        return buffer;
    }
    
    public static ByteBuf writeOld(final ByteBuf buffer, int value) {
        while ((value & 0xFFFFFF80) != 0x0) {
            buffer.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buffer.writeByte(value);
        return buffer;
    }
    
    static {
        VARINT_EXACT_BYTE_LENGTHS = new int[33];
        for (int i = 0; i <= 32; ++i) {
            VarInt.VARINT_EXACT_BYTE_LENGTHS[i] = (int)Math.ceil((31.0 - (i - 1)) / 7.0);
        }
        VarInt.VARINT_EXACT_BYTE_LENGTHS[32] = 1;
    }
}
