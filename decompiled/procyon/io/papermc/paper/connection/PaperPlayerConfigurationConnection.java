// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.util.Collection;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.bukkit.plugin.Plugin;
import java.util.Set;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.network.protocol.configuration.ClientboundResetChatPacket;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.translation.Translator;
import java.util.Locale;
import net.kyori.adventure.pointer.Pointer;
import net.kyori.adventure.identity.Identity;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import io.papermc.paper.dialog.PaperDialog;
import io.papermc.paper.dialog.Dialog;
import net.kyori.adventure.dialog.DialogLike;
import net.minecraft.network.protocol.Packet;
import net.kyori.adventure.util.MonkeyBars;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import java.util.UUID;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.function.Consumer;
import java.util.Objects;
import net.kyori.adventure.resource.ResourcePackCallback;
import java.util.Optional;
import net.kyori.adventure.resource.ResourcePackInfo;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import java.util.ArrayList;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.minecraft.server.level.ClientInformation;
import net.kyori.adventure.pointer.Pointers;
import net.kyori.adventure.audience.Audience;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public class PaperPlayerConfigurationConnection extends PaperCommonConnection<ServerConfigurationPacketListenerImpl> implements PlayerConfigurationConnection, Audience, PluginMessageBridgeImpl
{
    private Pointers adventurePointers;
    
    public PaperPlayerConfigurationConnection(final ServerConfigurationPacketListenerImpl packetListener) {
        super(packetListener);
    }
    
    @Override
    public ClientInformation getClientInformation() {
        return ((ServerConfigurationPacketListenerImpl)super.handle).clientInformation;
    }
    
    @Override
    public void sendResourcePacks(final ResourcePackRequest request) {
        final List<ClientboundResourcePackPushPacket> packs = new ArrayList<ClientboundResourcePackPushPacket>(request.packs().size());
        if (request.replace()) {
            this.clearResourcePacks();
        }
        final Component prompt = PaperAdventure.asVanilla(request.prompt());
        final Iterator<ResourcePackInfo> iter = request.packs().iterator();
        while (iter.hasNext()) {
            final ResourcePackInfo pack = iter.next();
            packs.add(new ClientboundResourcePackPushPacket(pack.id(), pack.uri().toASCIIString(), pack.hash(), request.required(), iter.hasNext() ? Optional.empty() : Optional.ofNullable(prompt)));
            if (request.callback() != ResourcePackCallback.noOp()) {
                ((T)super.handle).packCallbacks.put(pack.id(), request.callback());
            }
        }
        final List<ClientboundResourcePackPushPacket> list = packs;
        final ServerConfigurationPacketListenerImpl obj = (ServerConfigurationPacketListenerImpl)super.handle;
        Objects.requireNonNull(obj);
        list.forEach(obj::send);
    }
    
    @Override
    public void removeResourcePacks(final UUID id, final UUID... others) {
        final List<ClientboundResourcePackPopPacket> nonEmptyArrayToList = MonkeyBars.nonEmptyArrayToList(pack -> new ClientboundResourcePackPopPacket(Optional.of(pack)), id, others);
        final ServerConfigurationPacketListenerImpl obj = (ServerConfigurationPacketListenerImpl)super.handle;
        Objects.requireNonNull(obj);
        nonEmptyArrayToList.forEach(obj::send);
    }
    
    @Override
    public void clearResourcePacks() {
        ((T)super.handle).send(new ClientboundResourcePackPopPacket(Optional.empty()));
    }
    
    @Override
    public void showDialog(final DialogLike dialog) {
        ((T)super.handle).send(new ClientboundShowDialogPacket(PaperDialog.bukkitToMinecraftHolder((Dialog)dialog)));
    }
    
    @Override
    public void closeDialog() {
        ((T)super.handle).send(ClientboundClearDialogPacket.INSTANCE);
    }
    
    @Override
    public Pointers pointers() {
        if (this.adventurePointers == null) {
            this.adventurePointers = (Pointers)Pointers.builder().withDynamic((Pointer)Identity.NAME, () -> ((T)super.handle).getOwner().name()).withDynamic((Pointer)Identity.UUID, () -> ((T)super.handle).getOwner().id()).withDynamic((Pointer)Identity.LOCALE, () -> Objects.requireNonNullElse(Translator.parseLocale(((ServerConfigurationPacketListenerImpl)super.handle).clientInformation.language()), Locale.US)).build();
        }
        return this.adventurePointers;
    }
    
    @Override
    public Audience getAudience() {
        return this;
    }
    
    @Override
    public PlayerProfile getProfile() {
        return CraftPlayerProfile.asBukkitCopy(((T)super.handle).getOwner());
    }
    
    @Override
    public void clearChat() {
        ((T)super.handle).send(ClientboundResetChatPacket.INSTANCE);
    }
    
    @Override
    public void completeReconfiguration() {
        final ConfigurationTask task = ((ServerConfigurationPacketListenerImpl)super.handle).currentTask;
        if (task != null) {
            return;
        }
        ((ServerConfigurationPacketListenerImpl)super.handle).returnToWorld();
    }
    
    @Override
    public Set<String> channels() {
        return ((T)super.handle).pluginMessagerChannels;
    }
    
    @Override
    public void sendPluginMessage(final Plugin source, final String channel, final byte[] message) {
        StandardMessenger.validatePluginMessage(((T)super.handle).cserver.getMessenger(), source, channel, message);
        if (this.channels().contains(channel)) {
            final Identifier id = Identifier.parse(StandardMessenger.validateAndCorrectChannel(channel));
            final ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(new DiscardedPayload(id, message));
            ((T)super.handle).send(packet);
        }
    }
    
    @Override
    public Set<String> getListeningPluginChannels() {
        return Set.copyOf((Collection<? extends String>)this.channels());
    }
    
    @Override
    public boolean isConnected() {
        return ((T)super.handle).connection.isConnected();
    }
}
