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

public class ServerboundPlayerAbilitiesPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerAbilitiesPacket> STREAM_CODEC;
    private static final int FLAG_FLYING = 2;
    private final boolean isFlying;
    
    public ServerboundPlayerAbilitiesPacket(final Abilities abilities) {
        this.isFlying = abilities.flying;
    }
    
    private ServerboundPlayerAbilitiesPacket(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        this.isFlying = ((_byte & 0x2) != 0x0);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        byte b = 0;
        if (this.isFlying) {
            b |= 0x2;
        }
        buffer.writeByte(b);
    }
    
    @Override
    public PacketType<ServerboundPlayerAbilitiesPacket> type() {
        return GamePacketTypes.SERVERBOUND_PLAYER_ABILITIES;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handlePlayerAbilities(this);
    }
    
    public boolean isFlying() {
        return this.isFlying;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundPlayerAbilitiesPacket::write, ServerboundPlayerAbilitiesPacket::new);
    }
}
