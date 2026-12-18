// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerAbilitiesPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerAbilitiesPacket> STREAM_CODEC;
    private static final int FLAG_INVULNERABLE = 1;
    private static final int FLAG_FLYING = 2;
    private static final int FLAG_CAN_FLY = 4;
    private static final int FLAG_INSTABUILD = 8;
    private final boolean invulnerable;
    private final boolean isFlying;
    private final boolean canFly;
    private final boolean instabuild;
    private final float flyingSpeed;
    private final float walkingSpeed;
    
    public ClientboundPlayerAbilitiesPacket(final Abilities abilities) {
        this.invulnerable = abilities.invulnerable;
        this.isFlying = abilities.flying;
        this.canFly = abilities.mayfly;
        this.instabuild = abilities.instabuild;
        this.flyingSpeed = abilities.getFlyingSpeed();
        this.walkingSpeed = abilities.getWalkingSpeed();
    }
    
    private ClientboundPlayerAbilitiesPacket(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        this.invulnerable = ((_byte & 0x1) != 0x0);
        this.isFlying = ((_byte & 0x2) != 0x0);
        this.canFly = ((_byte & 0x4) != 0x0);
        this.instabuild = ((_byte & 0x8) != 0x0);
        this.flyingSpeed = buffer.readFloat();
        this.walkingSpeed = buffer.readFloat();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        byte b = 0;
        if (this.invulnerable) {
            b |= 0x1;
        }
        if (this.isFlying) {
            b |= 0x2;
        }
        if (this.canFly) {
            b |= 0x4;
        }
        if (this.instabuild) {
            b |= 0x8;
        }
        buffer.writeByte(b);
        buffer.writeFloat(this.flyingSpeed);
        buffer.writeFloat(this.walkingSpeed);
    }
    
    @Override
    public PacketType<ClientboundPlayerAbilitiesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_ABILITIES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handlePlayerAbilities(this);
    }
    
    public boolean isInvulnerable() {
        return this.invulnerable;
    }
    
    public boolean isFlying() {
        return this.isFlying;
    }
    
    public boolean canFly() {
        return this.canFly;
    }
    
    public boolean canInstabuild() {
        return this.instabuild;
    }
    
    public float getFlyingSpeed() {
        return this.flyingSpeed;
    }
    
    public float getWalkingSpeed() {
        return this.walkingSpeed;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPlayerAbilitiesPacket::write, ClientboundPlayerAbilitiesPacket::new);
    }
}
