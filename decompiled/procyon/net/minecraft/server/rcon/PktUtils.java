// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon;

import java.nio.charset.StandardCharsets;

public class PktUtils
{
    public static final int MAX_PACKET_SIZE = 1460;
    public static final char[] HEX_CHAR;
    
    public static String stringFromByteArray(final byte[] input, final int offset, final int length) {
        int i;
        int i2;
        for (i = length - 1, i2 = ((offset > i) ? i : offset); 0 != input[i2] && i2 < i; ++i2) {}
        return new String(input, offset, i2 - offset, StandardCharsets.UTF_8);
    }
    
    public static int intFromByteArray(final byte[] input, final int offset) {
        return intFromByteArray(input, offset, input.length);
    }
    
    public static int intFromByteArray(final byte[] input, final int offset, final int length) {
        return (0 > length - offset - 4) ? 0 : (input[offset + 3] << 24 | (input[offset + 2] & 0xFF) << 16 | (input[offset + 1] & 0xFF) << 8 | (input[offset] & 0xFF));
    }
    
    public static int intFromNetworkByteArray(final byte[] input, final int offset, final int length) {
        return (0 > length - offset - 4) ? 0 : (input[offset] << 24 | (input[offset + 1] & 0xFF) << 16 | (input[offset + 2] & 0xFF) << 8 | (input[offset + 3] & 0xFF));
    }
    
    public static String toHexString(final byte input) {
        return "" + PktUtils.HEX_CHAR[(input & 0xF0) >>> 4] + PktUtils.HEX_CHAR[input & 0xF];
    }
    
    static {
        HEX_CHAR = new char[] { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
    }
}
