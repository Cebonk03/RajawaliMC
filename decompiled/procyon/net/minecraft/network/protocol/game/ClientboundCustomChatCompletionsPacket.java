// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.Collection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundCustomChatCompletionsPacket(Action action, List<String> entries) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundCustomChatCompletionsPacket> STREAM_CODEC;
    
    private ClientboundCustomChatCompletionsPacket(final FriendlyByteBuf buffer) {
        this(buffer.readEnum(Action.class), buffer.readList(FriendlyByteBuf::readUtf));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.action);
        buffer.writeCollection(this.entries, FriendlyByteBuf::writeUtf);
    }
    
    @Override
    public PacketType<ClientboundCustomChatCompletionsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_CUSTOM_CHAT_COMPLETIONS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleCustomChatCompletions(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundCustomChatCompletionsPacket::write, ClientboundCustomChatCompletionsPacket::new);
    }
    
    public enum Action
    {
        ADD, 
        REMOVE, 
        SET;
    }
}
