// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerCombatEnterPacket implements Packet<ClientGamePacketListener>
{
    public static final ClientboundPlayerCombatEnterPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundPlayerCombatEnterPacket> STREAM_CODEC;
    
    private ClientboundPlayerCombatEnterPacket() {
    }
    
    @Override
    public PacketType<ClientboundPlayerCombatEnterPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_COMBAT_ENTER;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handlePlayerCombatEnter(this);
    }
    
    static {
        INSTANCE = new ClientboundPlayerCombatEnterPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundPlayerCombatEnterPacket.INSTANCE);
    }
}
