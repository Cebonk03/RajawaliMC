// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.nio.charset.StandardCharsets;
import io.netty.buffer.ByteBuf;

public class LegacyProtocolUtils
{
    public static final int CUSTOM_PAYLOAD_PACKET_ID = 250;
    public static final String CUSTOM_PAYLOAD_PACKET_PING_CHANNEL = "MC|PingHost";
    public static final int GET_INFO_PACKET_ID = 254;
    public static final int GET_INFO_PACKET_VERSION_1 = 1;
    public static final int DISCONNECT_PACKET_ID = 255;
    public static final int FAKE_PROTOCOL_VERSION = 127;
    
    public static void writeLegacyString(final ByteBuf buffer, final String string) {
        buffer.writeShort(string.length());
        buffer.writeCharSequence(string, StandardCharsets.UTF_16BE);
    }
    
    public static String readLegacyString(final ByteBuf buffer) {
        final int _short = buffer.readShort();
        final int i = _short * 2;
        final String string = buffer.toString(buffer.readerIndex(), i, StandardCharsets.UTF_16BE);
        buffer.skipBytes(i);
        return string;
    }
}
