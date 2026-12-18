// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamEncoder;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.UUID;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundPlayerInfoRemovePacket(List<UUID> profileIds) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerInfoRemovePacket> STREAM_CODEC;
    
    private ClientboundPlayerInfoRemovePacket(final FriendlyByteBuf buffer) {
        this(buffer.readList(UUIDUtil.STREAM_CODEC));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.profileIds, UUIDUtil.STREAM_CODEC);
    }
    
    @Override
    public PacketType<ClientboundPlayerInfoRemovePacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_INFO_REMOVE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handlePlayerInfoRemove(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPlayerInfoRemovePacket::write, ClientboundPlayerInfoRemovePacket::new);
    }
}
