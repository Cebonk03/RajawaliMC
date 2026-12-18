// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundProjectilePowerPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundProjectilePowerPacket> STREAM_CODEC;
    private final int id;
    private final double accelerationPower;
    
    public ClientboundProjectilePowerPacket(final int id, final double accelerationPower) {
        this.id = id;
        this.accelerationPower = accelerationPower;
    }
    
    private ClientboundProjectilePowerPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.accelerationPower = buffer.readDouble();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeDouble(this.accelerationPower);
    }
    
    @Override
    public PacketType<ClientboundProjectilePowerPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PROJECTILE_POWER;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleProjectilePowerPacket(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    public double getAccelerationPower() {
        return this.accelerationPower;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundProjectilePowerPacket::write, ClientboundProjectilePowerPacket::new);
    }
}
