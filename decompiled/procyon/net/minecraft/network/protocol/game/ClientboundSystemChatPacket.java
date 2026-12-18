// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

record ClientboundSystemChatPacket(Component content, boolean overlay) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSystemChatPacket> STREAM_CODEC;
    
    public ClientboundSystemChatPacket(final BaseComponent[] content, final boolean overlay) {
        this(CraftChatMessage.bungeeToVanilla(content), overlay);
    }
    
    public ClientboundSystemChatPacket(final net.kyori.adventure.text.Component content, final boolean overlay) {
        this(PaperAdventure.asVanilla(content), overlay);
    }
    
    @Override
    public PacketType<ClientboundSystemChatPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SYSTEM_CHAT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSystemChat(this);
    }
    
    @Override
    public boolean isSkippable() {
        return true;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.TRUSTED_STREAM_CODEC, ClientboundSystemChatPacket::content, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundSystemChatPacket::overlay, ClientboundSystemChatPacket::new);
    }
}
