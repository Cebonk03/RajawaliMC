// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.BitSet;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundLightUpdatePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundLightUpdatePacket> STREAM_CODEC;
    private final int x;
    private final int z;
    private final ClientboundLightUpdatePacketData lightData;
    
    public ClientboundLightUpdatePacket(final ChunkPos chunkPos, final LevelLightEngine lightEngine, final BitSet skyLight, final BitSet blockLight) {
        this.x = chunkPos.x;
        this.z = chunkPos.z;
        this.lightData = new ClientboundLightUpdatePacketData(chunkPos, lightEngine, skyLight, blockLight);
    }
    
    private ClientboundLightUpdatePacket(final FriendlyByteBuf buffer) {
        this.x = buffer.readVarInt();
        this.z = buffer.readVarInt();
        this.lightData = new ClientboundLightUpdatePacketData(buffer, this.x, this.z);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.x);
        buffer.writeVarInt(this.z);
        this.lightData.write(buffer);
    }
    
    @Override
    public PacketType<ClientboundLightUpdatePacket> type() {
        return GamePacketTypes.CLIENTBOUND_LIGHT_UPDATE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleLightUpdatePacket(this);
    }
    
    public int getX() {
        return this.x;
    }
    
    public int getZ() {
        return this.z;
    }
    
    public ClientboundLightUpdatePacketData getLightData() {
        return this.lightData;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundLightUpdatePacket::write, ClientboundLightUpdatePacket::new);
    }
}
