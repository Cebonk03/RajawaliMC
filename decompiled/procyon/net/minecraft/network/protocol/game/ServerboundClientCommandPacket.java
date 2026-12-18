// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundClientCommandPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundClientCommandPacket> STREAM_CODEC;
    private final Action action;
    
    public ServerboundClientCommandPacket(final Action action) {
        this.action = action;
    }
    
    private ServerboundClientCommandPacket(final FriendlyByteBuf buffer) {
        this.action = buffer.readEnum(Action.class);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.action);
    }
    
    @Override
    public PacketType<ServerboundClientCommandPacket> type() {
        return GamePacketTypes.SERVERBOUND_CLIENT_COMMAND;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleClientCommand(this);
    }
    
    public Action getAction() {
        return this.action;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundClientCommandPacket::write, ServerboundClientCommandPacket::new);
    }
    
    public enum Action
    {
        PERFORM_RESPAWN, 
        REQUEST_STATS;
    }
}
