/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.connection.PaperCommonConnection;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.connection.PluginMessageBridgeImpl;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.PaperDialog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.pointer.Pointers;
import net.kyori.adventure.resource.ResourcePackCallback;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.translation.Translator;
import net.kyori.adventure.util.MonkeyBars;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.network.protocol.configuration.ClientboundResetChatPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.jspecify.annotations.Nullable;

public class PaperPlayerConfigurationConnection
extends PaperCommonConnection<ServerConfigurationPacketListenerImpl>
implements PlayerConfigurationConnection,
Audience,
PluginMessageBridgeImpl {
    private @Nullable Pointers adventurePointers;
    private static transient /* synthetic */ String UEgJEZJECe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPlayerConfigurationConnection(ServerConfigurationPacketListenerImpl packetListener) {
        super(packetListener);
    }

    @Override
    public ClientInformation getClientInformation() {
        return ((ServerConfigurationPacketListenerImpl)this.handle).clientInformation;
    }

    @Override
    public void sendResourcePacks(ResourcePackRequest request) {
        ArrayList<ClientboundResourcePackPushPacket> packs = new ArrayList<ClientboundResourcePackPushPacket>(request.packs().size());
        if (request.replace()) {
            this.clearResourcePacks();
        }
        Component prompt = PaperAdventure.asVanilla(request.prompt());
        Iterator<ResourcePackInfo> iter = request.packs().iterator();
        while (iter.hasNext()) {
            ResourcePackInfo pack = iter.next();
            packs.add(new ClientboundResourcePackPushPacket(pack.id(), pack.uri().toASCIIString(), pack.hash(), request.required(), iter.hasNext() ? Optional.empty() : Optional.ofNullable(prompt)));
            if (request.callback() == ResourcePackCallback.noOp()) continue;
            ((ServerConfigurationPacketListenerImpl)this.handle).packCallbacks.put(pack.id(), request.callback());
        }
        packs.forEach(((ServerConfigurationPacketListenerImpl)this.handle)::send);
    }

    @Override
    public void removeResourcePacks(UUID id, UUID ... others) {
        MonkeyBars.nonEmptyArrayToList(pack -> new ClientboundResourcePackPopPacket(Optional.of(pack)), id, others).forEach(((ServerConfigurationPacketListenerImpl)this.handle)::send);
    }

    @Override
    public void clearResourcePacks() {
        ((ServerConfigurationPacketListenerImpl)this.handle).send(new ClientboundResourcePackPopPacket(Optional.empty()));
    }

    @Override
    public void showDialog(DialogLike dialog) {
        ((ServerConfigurationPacketListenerImpl)this.handle).send(new ClientboundShowDialogPacket(PaperDialog.bukkitToMinecraftHolder((Dialog)dialog)));
    }

    @Override
    public void closeDialog() {
        ((ServerConfigurationPacketListenerImpl)this.handle).send(ClientboundClearDialogPacket.INSTANCE);
    }

    @Override
    public Pointers pointers() {
        if (this.adventurePointers == null) {
            this.adventurePointers = (Pointers)Pointers.builder().withDynamic(Identity.NAME, () -> ((ServerConfigurationPacketListenerImpl)this.handle).getOwner().name()).withDynamic(Identity.UUID, () -> ((ServerConfigurationPacketListenerImpl)this.handle).getOwner().id()).withDynamic(Identity.LOCALE, () -> Objects.requireNonNullElse(Translator.parseLocale(((ServerConfigurationPacketListenerImpl)this.handle).clientInformation.language()), Locale.US)).build();
        }
        return this.adventurePointers;
    }

    @Override
    public Audience getAudience() {
        return this;
    }

    @Override
    public PlayerProfile getProfile() {
        return CraftPlayerProfile.asBukkitCopy(((ServerConfigurationPacketListenerImpl)this.handle).getOwner());
    }

    @Override
    public void clearChat() {
        ((ServerConfigurationPacketListenerImpl)this.handle).send(ClientboundResetChatPacket.INSTANCE);
    }

    @Override
    public void completeReconfiguration() {
        ConfigurationTask task = ((ServerConfigurationPacketListenerImpl)this.handle).currentTask;
        if (task != null) {
            return;
        }
        ((ServerConfigurationPacketListenerImpl)this.handle).returnToWorld();
    }

    @Override
    public Set<String> channels() {
        return ((ServerConfigurationPacketListenerImpl)this.handle).pluginMessagerChannels;
    }

    @Override
    public void sendPluginMessage(Plugin source, String channel, byte[] message) {
        StandardMessenger.validatePluginMessage(((ServerConfigurationPacketListenerImpl)this.handle).cserver.getMessenger(), source, channel, message);
        if (this.channels().contains(channel)) {
            Identifier id = Identifier.parse(StandardMessenger.validateAndCorrectChannel(channel));
            ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(new DiscardedPayload(id, message));
            ((ServerConfigurationPacketListenerImpl)this.handle).send(packet);
        }
    }

    @Override
    public Set<String> getListeningPluginChannels() {
        return Set.copyOf(this.channels());
    }

    @Override
    public boolean isConnected() {
        return ((ServerConfigurationPacketListenerImpl)this.handle).connection.isConnected();
    }
}

