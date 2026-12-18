// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.HashMap;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Map;
import net.minecraft.network.protocol.Packet;

record ClientboundCustomReportDetailsPacket(Map<String, String> details) implements Packet<ClientCommonPacketListener> {
    private static final int MAX_DETAIL_KEY_LENGTH = 128;
    private static final int MAX_DETAIL_VALUE_LENGTH = 4096;
    private static final int MAX_DETAIL_COUNT = 32;
    private static final StreamCodec<ByteBuf, Map<String, String>> DETAILS_STREAM_CODEC;
    public static final StreamCodec<ByteBuf, ClientboundCustomReportDetailsPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundCustomReportDetailsPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_CUSTOM_REPORT_DETAILS;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleCustomReportDetails(this);
    }
    
    static {
        DETAILS_STREAM_CODEC = ByteBufCodecs.map((IntFunction<? extends Map<String, String>>)HashMap::new, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.stringUtf8(128), (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.stringUtf8(4096), 32);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Map<String, String>>)ClientboundCustomReportDetailsPacket.DETAILS_STREAM_CODEC, ClientboundCustomReportDetailsPacket::details, ClientboundCustomReportDetailsPacket::new);
    }
}
