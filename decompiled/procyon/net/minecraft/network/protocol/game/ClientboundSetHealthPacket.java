// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetHealthPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetHealthPacket> STREAM_CODEC;
    private final float health;
    private final int food;
    private final float saturation;
    
    public ClientboundSetHealthPacket(final float health, final int food, final float saturation) {
        this.health = health;
        this.food = food;
        this.saturation = saturation;
    }
    
    private ClientboundSetHealthPacket(final FriendlyByteBuf buffer) {
        this.health = buffer.readFloat();
        this.food = buffer.readVarInt();
        this.saturation = buffer.readFloat();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeFloat(this.health);
        buffer.writeVarInt(this.food);
        buffer.writeFloat(this.saturation);
    }
    
    @Override
    public PacketType<ClientboundSetHealthPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_HEALTH;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetHealth(this);
    }
    
    public float getHealth() {
        return this.health;
    }
    
    public int getFood() {
        return this.food;
    }
    
    public float getSaturation() {
        return this.saturation;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetHealthPacket::write, ClientboundSetHealthPacket::new);
    }
}
