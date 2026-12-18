// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetPassengersPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetPassengersPacket> STREAM_CODEC;
    private final int vehicle;
    private final int[] passengers;
    
    public ClientboundSetPassengersPacket(final Entity vehicle) {
        this.vehicle = vehicle.getId();
        final List<Entity> passengers = vehicle.getPassengers();
        this.passengers = new int[passengers.size()];
        for (int i = 0; i < passengers.size(); ++i) {
            this.passengers[i] = passengers.get(i).getId();
        }
    }
    
    private ClientboundSetPassengersPacket(final FriendlyByteBuf buffer) {
        this.vehicle = buffer.readVarInt();
        this.passengers = buffer.readVarIntArray();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.vehicle);
        buffer.writeVarIntArray(this.passengers);
    }
    
    @Override
    public PacketType<ClientboundSetPassengersPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_PASSENGERS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetEntityPassengersPacket(this);
    }
    
    public int[] getPassengers() {
        return this.passengers;
    }
    
    public int getVehicle() {
        return this.vehicle;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetPassengersPacket::write, ClientboundSetPassengersPacket::new);
    }
}
