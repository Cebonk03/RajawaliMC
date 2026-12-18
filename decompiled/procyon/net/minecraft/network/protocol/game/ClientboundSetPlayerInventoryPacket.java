// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.Packet;

record ClientboundSetPlayerInventoryPacket(int slot, ItemStack contents) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetPlayerInventoryPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundSetPlayerInventoryPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_PLAYER_INVENTORY;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetPlayerInventory(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundSetPlayerInventoryPacket::slot, (StreamCodec<? super RegistryFriendlyByteBuf, ItemStack>)ItemStack.OPTIONAL_STREAM_CODEC, ClientboundSetPlayerInventoryPacket::contents, ClientboundSetPlayerInventoryPacket::new);
    }
}
