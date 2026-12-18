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

public class ClientboundSetBorderWarningDelayPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetBorderWarningDelayPacket> STREAM_CODEC;
    private final int warningDelay;
    
    public ClientboundSetBorderWarningDelayPacket(final WorldBorder worldBorder) {
        this.warningDelay = worldBorder.getWarningTime();
    }
    
    private ClientboundSetBorderWarningDelayPacket(final FriendlyByteBuf buffer) {
        this.warningDelay = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.warningDelay);
    }
    
    @Override
    public PacketType<ClientboundSetBorderWarningDelayPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_BORDER_WARNING_DELAY;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetBorderWarningDelay(this);
    }
    
    public int getWarningDelay() {
        return this.warningDelay;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetBorderWarningDelayPacket::write, ClientboundSetBorderWarningDelayPacket::new);
    }
}
