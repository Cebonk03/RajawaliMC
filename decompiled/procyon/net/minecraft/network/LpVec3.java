// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import io.netty.buffer.ByteBuf;

public class LpVec3
{
    private static final int DATA_BITS = 15;
    private static final int DATA_BITS_MASK = 32767;
    private static final double MAX_QUANTIZED_VALUE = 32766.0;
    private static final int SCALE_BITS = 2;
    private static final int SCALE_BITS_MASK = 3;
    private static final int CONTINUATION_FLAG = 4;
    private static final int X_OFFSET = 3;
    private static final int Y_OFFSET = 18;
    private static final int Z_OFFSET = 33;
    public static final double ABS_MAX_VALUE = 1.7179869183E10;
    public static final double ABS_MIN_VALUE = 3.051944088384301E-5;
    
    public static boolean hasContinuationBit(final int bytes) {
        return (bytes & 0x4) == 0x4;
    }
    
    public static Vec3 read(final ByteBuf buffer) {
        final int unsignedByte = buffer.readUnsignedByte();
        if (unsignedByte == 0) {
            return Vec3.ZERO;
        }
        final int unsignedByte2 = buffer.readUnsignedByte();
        final long unsignedInt = buffer.readUnsignedInt();
        final long l = unsignedInt << 16 | (long)(unsignedByte2 << 8) | (long)unsignedByte;
        long l2 = unsignedByte & 0x3;
        if (hasContinuationBit(unsignedByte)) {
            l2 |= ((long)VarInt.read(buffer) & 0xFFFFFFFFL) << 2;
        }
        return new Vec3(unpack(l >> 3) * l2, unpack(l >> 18) * l2, unpack(l >> 33) * l2);
    }
    
    public static void write(final ByteBuf buffer, final Vec3 vector) {
        final double d = sanitize(vector.x);
        final double d2 = sanitize(vector.y);
        final double d3 = sanitize(vector.z);
        final double max = Mth.absMax(d, Mth.absMax(d2, d3));
        if (max < 3.051944088384301E-5) {
            buffer.writeByte(0);
        }
        else {
            final long l = Mth.ceilLong(max);
            final boolean flag = (l & 0x3L) != l;
            final long l2 = flag ? ((l & 0x3L) | 0x4L) : l;
            final long l3 = pack(d / l) << 3;
            final long l4 = pack(d2 / l) << 18;
            final long l5 = pack(d3 / l) << 33;
            final long l6 = l2 | l3 | l4 | l5;
            buffer.writeByte((byte)l6);
            buffer.writeByte((byte)(l6 >> 8));
            buffer.writeInt((int)(l6 >> 16));
            if (flag) {
                VarInt.write(buffer, (int)(l >> 2));
            }
        }
    }
    
    private static double sanitize(final double value) {
        return Double.isNaN(value) ? 0.0 : Math.clamp(value, -1.7179869183E10, 1.7179869183E10);
    }
    
    private static long pack(final double unpacked) {
        return Math.round((unpacked * 0.5 + 0.5) * 32766.0);
    }
    
    private static double unpack(final long packed) {
        return Math.min((double)(packed & 0x7FFFL), 32766.0) * 2.0 / 32766.0 - 1.0;
    }
}
