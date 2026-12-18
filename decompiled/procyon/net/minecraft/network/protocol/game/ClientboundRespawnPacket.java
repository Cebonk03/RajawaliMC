// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundRespawnPacket(CommonPlayerSpawnInfo commonPlayerSpawnInfo, byte dataToKeep) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRespawnPacket> STREAM_CODEC;
    public static final byte KEEP_ATTRIBUTE_MODIFIERS = 1;
    public static final byte KEEP_ENTITY_DATA = 2;
    public static final byte KEEP_ALL_DATA = 3;
    
    private ClientboundRespawnPacket(final RegistryFriendlyByteBuf buffer) {
        this(new CommonPlayerSpawnInfo(buffer), buffer.readByte());
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        this.commonPlayerSpawnInfo.write(buffer);
        buffer.writeByte(this.dataToKeep);
    }
    
    @Override
    public PacketType<ClientboundRespawnPacket> type() {
        return GamePacketTypes.CLIENTBOUND_RESPAWN;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRespawn(this);
    }
    
    public boolean shouldKeep(final byte data) {
        return (this.dataToKeep & data) != 0x0;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundRespawnPacket::write, ClientboundRespawnPacket::new);
    }
}
