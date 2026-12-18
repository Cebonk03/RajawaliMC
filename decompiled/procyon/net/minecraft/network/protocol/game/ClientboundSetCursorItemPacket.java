// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.Packet;

record ClientboundSetCursorItemPacket(ItemStack contents) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetCursorItemPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundSetCursorItemPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_CURSOR_ITEM;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetCursorItem(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ItemStack>)ItemStack.OPTIONAL_STREAM_CODEC, ClientboundSetCursorItemPacket::contents, ClientboundSetCursorItemPacket::new);
    }
}
