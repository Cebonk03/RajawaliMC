// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundClearDialogPacket implements Packet<ClientCommonPacketListener>
{
    public static final ClientboundClearDialogPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundClearDialogPacket> STREAM_CODEC;
    
    private ClientboundClearDialogPacket() {
    }
    
    @Override
    public PacketType<ClientboundClearDialogPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_CLEAR_DIALOG;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleClearDialog(this);
    }
    
    static {
        INSTANCE = new ClientboundClearDialogPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundClearDialogPacket.INSTANCE);
    }
}
