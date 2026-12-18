// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.UUID;
import net.minecraft.network.protocol.Packet;

record ServerboundResourcePackPacket(UUID id, Action action) implements Packet<ServerCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundResourcePackPacket> STREAM_CODEC;
    
    private ServerboundResourcePackPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readEnum(Action.class));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUUID(this.id);
        buffer.writeEnum(this.action);
    }
    
    @Override
    public PacketType<ServerboundResourcePackPacket> type() {
        return CommonPacketTypes.SERVERBOUND_RESOURCE_PACK;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handleResourcePackResponse(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundResourcePackPacket::write, ServerboundResourcePackPacket::new);
    }
    
    public enum Action
    {
        SUCCESSFULLY_LOADED, 
        DECLINED, 
        FAILED_DOWNLOAD, 
        ACCEPTED, 
        DOWNLOADED, 
        INVALID_URL, 
        FAILED_RELOAD, 
        DISCARDED;
        
        public boolean isTerminal() {
            return this != Action.ACCEPTED && this != Action.DOWNLOADED;
        }
    }
}
