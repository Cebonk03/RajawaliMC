// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetBorderWarningDistancePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetBorderWarningDistancePacket> STREAM_CODEC;
    private final int warningBlocks;
    
    public ClientboundSetBorderWarningDistancePacket(final WorldBorder worldBorder) {
        this.warningBlocks = worldBorder.getWarningBlocks();
    }
    
    private ClientboundSetBorderWarningDistancePacket(final FriendlyByteBuf buffer) {
        this.warningBlocks = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.warningBlocks);
    }
    
    @Override
    public PacketType<ClientboundSetBorderWarningDistancePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_BORDER_WARNING_DISTANCE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetBorderWarningDistance(this);
    }
    
    public int getWarningBlocks() {
        return this.warningBlocks;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetBorderWarningDistancePacket::write, ClientboundSetBorderWarningDistancePacket::new);
    }
}
