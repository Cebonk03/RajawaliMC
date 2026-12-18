// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.Identifier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSelectAdvancementsTabPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSelectAdvancementsTabPacket> STREAM_CODEC;
    private final Identifier tab;
    
    public ClientboundSelectAdvancementsTabPacket(final Identifier tab) {
        this.tab = tab;
    }
    
    private ClientboundSelectAdvancementsTabPacket(final FriendlyByteBuf buffer) {
        this.tab = buffer.readNullable(FriendlyByteBuf::readIdentifier);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeNullable(this.tab, FriendlyByteBuf::writeIdentifier);
    }
    
    @Override
    public PacketType<ClientboundSelectAdvancementsTabPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SELECT_ADVANCEMENTS_TAB;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSelectAdvancementsTab(this);
    }
    
    public Identifier getTab() {
        return this.tab;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSelectAdvancementsTabPacket::write, ClientboundSelectAdvancementsTabPacket::new);
    }
}
