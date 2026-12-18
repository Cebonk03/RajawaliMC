// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ConfigurationPacketTypes
{
    public static final PacketType<ClientboundCodeOfConductPacket> CLIENTBOUND_CODE_OF_CONDUCT;
    public static final PacketType<ClientboundFinishConfigurationPacket> CLIENTBOUND_FINISH_CONFIGURATION;
    public static final PacketType<ClientboundRegistryDataPacket> CLIENTBOUND_REGISTRY_DATA;
    public static final PacketType<ClientboundResetChatPacket> CLIENTBOUND_RESET_CHAT;
    public static final PacketType<ClientboundSelectKnownPacks> CLIENTBOUND_SELECT_KNOWN_PACKS;
    public static final PacketType<ClientboundUpdateEnabledFeaturesPacket> CLIENTBOUND_UPDATE_ENABLED_FEATURES;
    public static final PacketType<ServerboundAcceptCodeOfConductPacket> SERVERBOUND_ACCEPT_CODE_OF_CONDUCT;
    public static final PacketType<ServerboundFinishConfigurationPacket> SERVERBOUND_FINISH_CONFIGURATION;
    public static final PacketType<ServerboundSelectKnownPacks> SERVERBOUND_SELECT_KNOWN_PACKS;
    
    private static <T extends Packet<ClientConfigurationPacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerConfigurationPacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_CODE_OF_CONDUCT = createClientbound("code_of_conduct");
        CLIENTBOUND_FINISH_CONFIGURATION = createClientbound("finish_configuration");
        CLIENTBOUND_REGISTRY_DATA = createClientbound("registry_data");
        CLIENTBOUND_RESET_CHAT = createClientbound("reset_chat");
        CLIENTBOUND_SELECT_KNOWN_PACKS = createClientbound("select_known_packs");
        CLIENTBOUND_UPDATE_ENABLED_FEATURES = createClientbound("update_enabled_features");
        SERVERBOUND_ACCEPT_CODE_OF_CONDUCT = createServerbound("accept_code_of_conduct");
        SERVERBOUND_FINISH_CONFIGURATION = createServerbound("finish_configuration");
        SERVERBOUND_SELECT_KNOWN_PACKS = createServerbound("select_known_packs");
    }
}
