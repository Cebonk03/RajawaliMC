// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetEntityLinkPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetEntityLinkPacket> STREAM_CODEC;
    private final int sourceId;
    private final int destId;
    
    public ClientboundSetEntityLinkPacket(final Entity source, final Entity destination) {
        this.sourceId = source.getId();
        this.destId = ((destination != null) ? destination.getId() : 0);
    }
    
    private ClientboundSetEntityLinkPacket(final FriendlyByteBuf buffer) {
        this.sourceId = buffer.readInt();
        this.destId = buffer.readInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeInt(this.sourceId);
        buffer.writeInt(this.destId);
    }
    
    @Override
    public PacketType<ClientboundSetEntityLinkPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_ENTITY_LINK;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleEntityLinkPacket(this);
    }
    
    public int getSourceId() {
        return this.sourceId;
    }
    
    public int getDestId() {
        return this.destId;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetEntityLinkPacket::write, ClientboundSetEntityLinkPacket::new);
    }
}
