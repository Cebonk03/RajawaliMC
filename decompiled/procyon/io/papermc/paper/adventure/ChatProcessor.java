// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import net.minecraft.util.Util;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import net.kyori.adventure.audience.ForwardingAudience;
import org.bukkit.command.ConsoleCommandSender;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.key.Keyed;
import net.kyori.adventure.key.Key;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.Optionull;
import java.util.function.Function;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import org.bukkit.event.HandlerList;
import java.util.concurrent.ExecutionException;
import net.minecraft.ChatFormatting;
import org.bukkit.craftbukkit.CraftWorld;
import java.util.Collection;
import java.util.HashSet;
import io.papermc.paper.event.player.AbstractChatEvent;
import io.papermc.paper.event.player.ChatEvent;
import net.kyori.adventure.chat.SignedMessage;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.chat.ChatRenderer;
import org.bukkit.craftbukkit.util.Waitable;
import org.bukkit.event.Event;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.BitSet;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.kyori.adventure.text.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.ChatType;
import net.minecraft.resources.ResourceKey;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class ChatProcessor
{
    static final ResourceKey<ChatType> PAPER_RAW;
    static final String DEFAULT_LEGACY_FORMAT = "<%1$s> %2$s";
    final MinecraftServer server;
    final ServerPlayer player;
    final PlayerChatMessage message;
    final boolean async;
    final String craftbukkit$originalMessage;
    final Component paper$originalMessage;
    final OutgoingChatMessage outgoing;
    static final int MESSAGE_CHANGED = 1;
    static final int FORMAT_CHANGED = 2;
    static final int SENDER_CHANGED = 3;
    private final BitSet flags;
    
    public ChatProcessor(final MinecraftServer server, final ServerPlayer player, final PlayerChatMessage message, final boolean async) {
        this.flags = new BitSet(3);
        this.server = server;
        this.player = player;
        this.message = message;
        this.async = async;
        this.craftbukkit$originalMessage = ((message.unsignedContent() != null) ? LegacyComponentSerializer.legacySection().serialize(PaperAdventure.asAdventure(message.unsignedContent())) : message.signedContent());
        this.paper$originalMessage = PaperAdventure.asAdventure(this.message.decoratedContent());
        this.outgoing = OutgoingChatMessage.create(this.message);
    }
    
    public void process() {
        final boolean listenersOnAsyncEvent = canYouHearMe(AsyncPlayerChatEvent.getHandlerList());
        final boolean listenersOnSyncEvent = canYouHearMe(PlayerChatEvent.getHandlerList());
        if (listenersOnAsyncEvent || listenersOnSyncEvent) {
            final CraftPlayer player = this.player.getBukkitEntity();
            final AsyncPlayerChatEvent asyncChatEvent = new AsyncPlayerChatEvent(this.async, player, this.craftbukkit$originalMessage, new LazyPlayerSet(this.server));
            this.post(asyncChatEvent);
            if (listenersOnSyncEvent) {
                final PlayerChatEvent chatEvent = new PlayerChatEvent(player, asyncChatEvent.getMessage(), asyncChatEvent.getFormat(), asyncChatEvent.getRecipients());
                chatEvent.setCancelled(asyncChatEvent.isCancelled());
                this.queueIfAsyncOrRunImmediately(new Waitable<Void>() {
                    @Override
                    protected Void evaluate() {
                        ChatProcessor.this.post(chatEvent);
                        return null;
                    }
                });
                this.readLegacyModifications(chatEvent.getMessage(), chatEvent.getFormat(), chatEvent.getPlayer());
                this.processModern(this.modernRenderer(chatEvent.getFormat()), this.viewersFromLegacy(chatEvent.getRecipients()), this.modernMessage(chatEvent.getMessage()), chatEvent.getPlayer(), chatEvent.isCancelled());
            }
            else {
                this.readLegacyModifications(asyncChatEvent.getMessage(), asyncChatEvent.getFormat(), asyncChatEvent.getPlayer());
                this.processModern(this.modernRenderer(asyncChatEvent.getFormat()), this.viewersFromLegacy(asyncChatEvent.getRecipients()), this.modernMessage(asyncChatEvent.getMessage()), asyncChatEvent.getPlayer(), asyncChatEvent.isCancelled());
            }
        }
        else {
            this.processModern(defaultRenderer(), new LazyChatAudienceSet(this.server), this.paper$originalMessage, this.player.getBukkitEntity(), false);
        }
    }
    
    private ChatRenderer modernRenderer(final String format) {
        if (this.flags.get(2)) {
            return legacyRenderer(format);
        }
        return defaultRenderer();
    }
    
    private Component modernMessage(final String legacyMessage) {
        if (this.flags.get(1)) {
            return LegacyComponentSerializer.legacySection().deserialize(legacyMessage);
        }
        return this.paper$originalMessage;
    }
    
    private void readLegacyModifications(final String message, final String format, final Player playerSender) {
        this.flags.set(1, !message.equals(this.craftbukkit$originalMessage));
        this.flags.set(2, !format.equals("<%1$s> %2$s"));
        this.flags.set(3, playerSender != this.player.getBukkitEntity());
    }
    
    private void processModern(final ChatRenderer renderer, final Set<Audience> viewers, final Component message, final Player player, final boolean cancelled) {
        final PlayerChatMessage.AdventureView signedMessage = this.message.adventureView();
        final AsyncChatEvent ae = new AsyncChatEvent(this.async, player, viewers, renderer, message, this.paper$originalMessage, signedMessage);
        ae.setCancelled(cancelled);
        this.post(ae);
        final boolean listenersOnSyncEvent = canYouHearMe(ChatEvent.getHandlerList());
        if (listenersOnSyncEvent) {
            this.queueIfAsyncOrRunImmediately(new Waitable<Void>() {
                @Override
                protected Void evaluate() {
                    final ChatEvent chatEvent = new ChatEvent(player, ae.viewers(), ae.renderer(), ae.message(), ChatProcessor.this.paper$originalMessage, signedMessage);
                    chatEvent.setCancelled(ae.isCancelled());
                    ChatProcessor.this.post(chatEvent);
                    ChatProcessor.this.readModernModifications(chatEvent, renderer);
                    ChatProcessor.this.complete(chatEvent);
                    return null;
                }
            });
        }
        else {
            this.readModernModifications(ae, renderer);
            this.complete(ae);
        }
    }
    
    private void readModernModifications(final AbstractChatEvent chatEvent, final ChatRenderer originalRenderer) {
        this.flags.set(1, !chatEvent.message().equals(this.paper$originalMessage));
        if (originalRenderer != chatEvent.renderer()) {
            this.flags.set(2, true);
        }
    }
    
    private void complete(final AbstractChatEvent event) {
        if (event.isCancelled()) {
            return;
        }
        final CraftPlayer player = (CraftPlayer)event.getPlayer();
        final Component displayName = displayName(player);
        final Component message = event.message();
        final ChatRenderer renderer = event.renderer();
        final Set<Audience> viewers = event.viewers();
        final ResourceKey<ChatType> chatTypeKey = (renderer instanceof ChatRenderer.Default) ? ChatType.CHAT : ChatProcessor.PAPER_RAW;
        final ChatType.Bound chatType = ChatType.bind(chatTypeKey, this.player.level().registryAccess(), PaperAdventure.asVanilla(displayName(player)));
        OutgoingChat outgoingChat2 = null;
        Label_0124: {
            if (viewers instanceof final LazyChatAudienceSet lazyAudienceSet) {
                if (lazyAudienceSet.isLazy()) {
                    outgoingChat2 = new ServerOutgoingChat();
                    break Label_0124;
                }
            }
            outgoingChat2 = new ViewersOutgoingChat();
        }
        final OutgoingChat outgoingChat = outgoingChat2;
        if (this.flags.get(2)) {
            if (renderer instanceof final ChatRenderer.ViewerUnaware unaware) {
                outgoingChat.sendFormatChangedViewerUnaware(player, PaperAdventure.asVanilla(unaware.render(player, displayName, message)), viewers, chatType);
            }
            else {
                outgoingChat.sendFormatChangedViewerAware(player, displayName, message, renderer, viewers, chatType);
            }
        }
        else if (this.flags.get(1)) {
            if (!(renderer instanceof ChatRenderer.ViewerUnaware)) {
                throw new IllegalStateException("BUG: This should be a ViewerUnaware renderer at this point");
            }
            final ChatRenderer.ViewerUnaware unaware = (ChatRenderer.ViewerUnaware)renderer;
            final Component renderedComponent = (chatTypeKey == ChatType.CHAT) ? message : unaware.render(player, displayName, message);
            outgoingChat.sendMessageChanged(player, PaperAdventure.asVanilla(renderedComponent), viewers, chatType);
        }
        else {
            outgoingChat.sendOriginal(player, viewers, chatType);
        }
    }
    
    private Set<Audience> viewersFromLegacy(final Set<Player> recipients) {
        if (recipients instanceof final LazyPlayerSet lazyPlayerSet) {
            if (lazyPlayerSet.isLazy()) {
                return new LazyChatAudienceSet(this.server);
            }
        }
        final HashSet<Audience> viewers = new HashSet<Audience>(recipients);
        viewers.add(this.server.console);
        return viewers;
    }
    
    static String legacyDisplayName(final CraftPlayer player) {
        if (((CraftWorld)player.getWorld()).getHandle().paperConfig().scoreboards.useVanillaWorldScoreboardNameColoring) {
            return LegacyComponentSerializer.legacySection().serialize(player.teamDisplayName()) + String.valueOf(ChatFormatting.RESET);
        }
        return player.getDisplayName();
    }
    
    static Component displayName(final CraftPlayer player) {
        if (((CraftWorld)player.getWorld()).getHandle().paperConfig().scoreboards.useVanillaWorldScoreboardNameColoring) {
            return player.teamDisplayName();
        }
        return player.displayName();
    }
    
    private static ChatRenderer.Default defaultRenderer() {
        return (ChatRenderer.Default)ChatRenderer.defaultRenderer();
    }
    
    private static ChatRenderer legacyRenderer(final String format) {
        if ("<%1$s> %2$s".equals(format)) {
            return defaultRenderer();
        }
        return ChatRenderer.viewerUnaware((player, sourceDisplayName, message) -> LegacyComponentSerializer.legacySection().deserialize(legacyFormat(format, player, LegacyComponentSerializer.legacySection().serialize(message))));
    }
    
    static String legacyFormat(final String format, final Player player, final String message) {
        return String.format(format, legacyDisplayName((CraftPlayer)player), message);
    }
    
    private void queueIfAsyncOrRunImmediately(final Waitable<Void> waitable) {
        if (this.async) {
            this.server.processQueue.add(waitable);
        }
        else {
            waitable.run();
        }
        try {
            waitable.get();
        }
        catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        catch (final ExecutionException e2) {
            throw new RuntimeException("Exception processing chat", e2.getCause());
        }
    }
    
    private void post(final Event event) {
        this.server.server.getPluginManager().callEvent(event);
    }
    
    static boolean canYouHearMe(final HandlerList handlers) {
        return handlers.getRegisteredListeners().length > 0;
    }
    
    static {
        PAPER_RAW = ResourceKey.create((ResourceKey<? extends Registry<ChatType>>)Registries.CHAT_TYPE, Identifier.fromNamespaceAndPath("paper", "raw"));
    }
    
    interface OutgoingChat
    {
        default void sendFormatChangedViewerUnaware(final CraftPlayer player, final net.minecraft.network.chat.Component renderedMessage, final Set<Audience> viewers, final ChatType.Bound chatType) {
            this.sendMessageChanged(player, renderedMessage, viewers, chatType);
        }
        
        void sendFormatChangedViewerAware(final CraftPlayer p0, final Component p1, final Component p2, final ChatRenderer p3, final Set<Audience> p4, final ChatType.Bound p5);
        
        void sendMessageChanged(final CraftPlayer p0, final net.minecraft.network.chat.Component p1, final Set<Audience> p2, final ChatType.Bound p3);
        
        void sendOriginal(final CraftPlayer p0, final Set<Audience> p1, final ChatType.Bound p2);
    }
    
    final class ServerOutgoingChat implements OutgoingChat
    {
        @Override
        public void sendFormatChangedViewerAware(final CraftPlayer player, final Component displayName, final Component message, final ChatRenderer renderer, final Set<Audience> viewers, final ChatType.Bound chatType) {
            ChatProcessor.this.server.getPlayerList().broadcastChatMessage(ChatProcessor.this.message, ChatProcessor.this.player, chatType, viewer -> PaperAdventure.asVanilla(renderer.render(player, displayName, message, viewer)));
        }
        
        @Override
        public void sendMessageChanged(final CraftPlayer player, final net.minecraft.network.chat.Component renderedMessage, final Set<Audience> viewers, final ChatType.Bound chatType) {
            ChatProcessor.this.server.getPlayerList().broadcastChatMessage(ChatProcessor.this.message.withUnsignedContent(renderedMessage), ChatProcessor.this.player, chatType);
        }
        
        @Override
        public void sendOriginal(final CraftPlayer player, final Set<Audience> viewers, final ChatType.Bound chatType) {
            ChatProcessor.this.server.getPlayerList().broadcastChatMessage(ChatProcessor.this.message, ChatProcessor.this.player, chatType);
        }
    }
    
    final class ViewersOutgoingChat implements OutgoingChat
    {
        private static final Map<String, net.kyori.adventure.chat.ChatType> BUILT_IN_CHAT_TYPES;
        
        @Override
        public void sendFormatChangedViewerAware(final CraftPlayer player, final Component displayName, final Component message, final ChatRenderer renderer, final Set<Audience> viewers, final ChatType.Bound chatType) {
            this.broadcastToViewers((Collection<Audience>)viewers, chatType, v -> PaperAdventure.asVanilla(renderer.render(player, displayName, message, v)));
        }
        
        @Override
        public void sendMessageChanged(final CraftPlayer player, final net.minecraft.network.chat.Component renderedMessage, final Set<Audience> viewers, final ChatType.Bound chatType) {
            this.broadcastToViewers((Collection<Audience>)viewers, chatType, $ -> renderedMessage);
        }
        
        @Override
        public void sendOriginal(final CraftPlayer player, final Set<Audience> viewers, final ChatType.Bound chatType) {
            this.broadcastToViewers(viewers, chatType, null);
        }
        
        private void broadcastToViewers(final Collection<Audience> viewers, final ChatType.Bound chatType, final Function<Audience, net.minecraft.network.chat.Component> msgFunction) {
            for (final Audience viewer : viewers) {
                if (acceptsNative(viewer)) {
                    this.sendNative(viewer, chatType, msgFunction);
                }
                else {
                    final net.minecraft.network.chat.Component unsigned = Optionull.map(msgFunction, f -> f.apply(viewer));
                    final PlayerChatMessage msg = (unsigned == null) ? ChatProcessor.this.message : ChatProcessor.this.message.withUnsignedContent(unsigned);
                    viewer.sendMessage(msg.adventureView(), this.adventure(chatType));
                }
            }
        }
        
        private net.kyori.adventure.chat.ChatType.Bound adventure(final ChatType.Bound chatType) {
            final String stringKey = Objects.requireNonNull(chatType.chatType().unwrapKey().orElseThrow().identifier(), () -> "No key for '%s' in CHAT_TYPE registry.".formatted(chatType)).toString();
            net.kyori.adventure.chat.ChatType adventure = ViewersOutgoingChat.BUILT_IN_CHAT_TYPES.get(stringKey);
            if (adventure == null) {
                adventure = net.kyori.adventure.chat.ChatType.chatType((Keyed)Key.key(stringKey));
            }
            return adventure.bind((ComponentLike)PaperAdventure.asAdventure(chatType.name()), (ComponentLike)chatType.targetName().map((Function<? super net.minecraft.network.chat.Component, ? extends ComponentLike>)PaperAdventure::asAdventure).orElse(null));
        }
        
        private static boolean acceptsNative(final Audience viewer) {
            if (viewer instanceof Player || viewer instanceof ConsoleCommandSender) {
                return true;
            }
            if (viewer instanceof final ForwardingAudience.Single single) {
                return acceptsNative(single.audience());
            }
            return false;
        }
        
        private void sendNative(final Audience viewer, final ChatType.Bound chatType, final Function<Audience, net.minecraft.network.chat.Component> msgFunction) {
            if (viewer instanceof ConsoleCommandSender) {
                this.sendToServer(chatType, msgFunction);
            }
            else if (viewer instanceof final CraftPlayer craftPlayer) {
                craftPlayer.getHandle().sendChatMessage(ChatProcessor.this.outgoing, ChatProcessor.this.player.shouldFilterMessageTo(craftPlayer.getHandle()), chatType, Optionull.map(msgFunction, f -> f.apply(viewer)));
            }
            else {
                if (!(viewer instanceof ForwardingAudience.Single)) {
                    throw new IllegalStateException("Should only be a Player or Console or ForwardingAudience.Single pointing to one!");
                }
                final ForwardingAudience.Single single = (ForwardingAudience.Single)viewer;
                this.sendNative(single.audience(), chatType, msgFunction);
            }
        }
        
        private void sendToServer(final ChatType.Bound chatType, final Function<Audience, net.minecraft.network.chat.Component> msgFunction) {
            final PlayerChatMessage toConsoleMessage = (msgFunction == null) ? ChatProcessor.this.message : ChatProcessor.this.message.withUnsignedContent(msgFunction.apply(ChatProcessor.this.server.console));
            ChatProcessor.this.server.logChatMessage(toConsoleMessage.decoratedContent(), chatType, ChatProcessor.this.server.getPlayerList().verifyChatTrusted(toConsoleMessage) ? null : "Not Secure");
        }
        
        static {
            BUILT_IN_CHAT_TYPES = Util.make(() -> {
                final HashMap<String, net.kyori.adventure.chat.ChatType> map = new HashMap<String, net.kyori.adventure.chat.ChatType>();
                net.kyori.adventure.chat.ChatType.class.getDeclaredFields();
                final Field[] array;
                int i = 0;
                for (int length = array.length; i < length; ++i) {
                    final Field declaredField = array[i];
                    if (Modifier.isStatic(declaredField.getModifiers()) && declaredField.getType().equals(ChatType.class)) {
                        try {
                            final net.kyori.adventure.chat.ChatType type = (net.kyori.adventure.chat.ChatType)declaredField.get(null);
                            map.put(type.key().asString(), type);
                        }
                        catch (final ReflectiveOperationException ex) {}
                    }
                }
                return map;
            });
        }
    }
}
