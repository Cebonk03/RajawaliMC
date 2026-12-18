// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerCombatEndPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerCombatEndPacket> STREAM_CODEC;
    private final int duration;
    
    public ClientboundPlayerCombatEndPacket(final CombatTracker duration) {
        this(duration.getCombatDuration());
    }
    
    public ClientboundPlayerCombatEndPacket(final int duration) {
        this.duration = duration;
    }
    
    private ClientboundPlayerCombatEndPacket(final FriendlyByteBuf buffer) {
        this.duration = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.duration);
    }
    
    @Override
    public PacketType<ClientboundPlayerCombatEndPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_COMBAT_END;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handlePlayerCombatEnd(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPlayerCombatEndPacket::write, ClientboundPlayerCombatEndPacket::new);
    }
}
