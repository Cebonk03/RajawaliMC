// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundRemoveEntitiesPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundRemoveEntitiesPacket> STREAM_CODEC;
    private final IntList entityIds;
    
    public ClientboundRemoveEntitiesPacket(final IntList entityIds) {
        this.entityIds = new IntArrayList(entityIds);
    }
    
    public ClientboundRemoveEntitiesPacket(final int... entityIds) {
        this.entityIds = new IntArrayList(entityIds);
    }
    
    private ClientboundRemoveEntitiesPacket(final FriendlyByteBuf buffer) {
        this.entityIds = buffer.readIntIdList();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeIntIdList(this.entityIds);
    }
    
    @Override
    public PacketType<ClientboundRemoveEntitiesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_REMOVE_ENTITIES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRemoveEntities(this);
    }
    
    public IntList getEntityIds() {
        return this.entityIds;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundRemoveEntitiesPacket::write, ClientboundRemoveEntitiesPacket::new);
    }
}
