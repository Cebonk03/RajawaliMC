// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

record ClientboundDisconnectPacket(Component reason) implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundDisconnectPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundDisconnectPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_DISCONNECT;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleDisconnect(this);
    }
    
    static {
        STREAM_CODEC = ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.map((Function<? super Component, ? extends ClientboundDisconnectPacket>)ClientboundDisconnectPacket::new, (Function<? super ClientboundDisconnectPacket, ? extends Component>)ClientboundDisconnectPacket::reason);
    }
}
