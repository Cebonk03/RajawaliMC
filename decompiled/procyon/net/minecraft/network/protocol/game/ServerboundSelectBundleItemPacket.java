// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundSelectBundleItemPacket(int slotId, int selectedItemIndex) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundSelectBundleItemPacket> STREAM_CODEC;
    
    private ServerboundSelectBundleItemPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readVarInt());
        if (this.selectedItemIndex < 0 && this.selectedItemIndex != -1) {
            throw new IllegalArgumentException("Invalid selectedItemIndex: " + this.selectedItemIndex);
        }
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.slotId);
        buffer.writeVarInt(this.selectedItemIndex);
    }
    
    @Override
    public PacketType<ServerboundSelectBundleItemPacket> type() {
        return GamePacketTypes.SERVERBOUND_BUNDLE_ITEM_SELECTED;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleBundleItemSelectedPacket(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSelectBundleItemPacket::write, ServerboundSelectBundleItemPacket::new);
    }
}
