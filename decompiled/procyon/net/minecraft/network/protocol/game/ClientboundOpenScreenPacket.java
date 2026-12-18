// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundOpenScreenPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOpenScreenPacket> STREAM_CODEC;
    private final int containerId;
    private final MenuType<?> type;
    private final Component title;
    
    public ClientboundOpenScreenPacket(final int containerId, final MenuType<?> type, final Component title) {
        this.containerId = containerId;
        this.type = type;
        this.title = title;
    }
    
    @Override
    public PacketType<ClientboundOpenScreenPacket> type() {
        return GamePacketTypes.CLIENTBOUND_OPEN_SCREEN;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleOpenScreen(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    public MenuType<?> getType() {
        return this.type;
    }
    
    public Component getTitle() {
        return this.title;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.CONTAINER_ID, ClientboundOpenScreenPacket::getContainerId, (StreamCodec<? super RegistryFriendlyByteBuf, MenuType>)ByteBufCodecs.registry((ResourceKey<? extends Registry<MenuType>>)Registries.MENU), ClientboundOpenScreenPacket::getType, (StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.TRUSTED_STREAM_CODEC, ClientboundOpenScreenPacket::getTitle, ClientboundOpenScreenPacket::new);
    }
}
