// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.Optionull;
import net.minecraft.world.entity.player.PlayerModelPart;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.Objects;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.world.level.GameType;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import com.google.common.base.MoreObjects;
import net.minecraft.network.protocol.PacketType;
import java.util.UUID;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import java.util.Iterator;
import java.util.ArrayList;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.List;
import java.util.EnumSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerInfoUpdatePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundPlayerInfoUpdatePacket> STREAM_CODEC;
    private final EnumSet<Action> actions;
    private final List<Entry> entries;
    
    public ClientboundPlayerInfoUpdatePacket(final EnumSet<Action> actions, final Collection<ServerPlayer> players) {
        if (UniverseConfig.removePlayersFromTabList) {
            actions.remove(Action.UPDATE_LISTED);
        }
        this.actions = actions;
        final List<Entry> entries = new ArrayList<Entry>(players.size());
        for (final ServerPlayer player : players) {
            entries.add(new Entry(player));
        }
        this.entries = entries;
    }
    
    public ClientboundPlayerInfoUpdatePacket(Action action, final ServerPlayer player) {
        if (UniverseConfig.removePlayersFromTabList && action == Action.UPDATE_LISTED) {
            action = Action.UPDATE_HAT;
        }
        this.actions = EnumSet.of(action);
        this.entries = List.of(new Entry(player));
    }
    
    public ClientboundPlayerInfoUpdatePacket(final EnumSet<Action> actions, final List<Entry> entries) {
        if (UniverseConfig.removePlayersFromTabList) {
            actions.remove(Action.UPDATE_LISTED);
        }
        this.actions = actions;
        this.entries = entries;
    }
    
    public ClientboundPlayerInfoUpdatePacket(final EnumSet<Action> actions, final Entry entry) {
        if (UniverseConfig.removePlayersFromTabList) {
            actions.remove(Action.UPDATE_LISTED);
        }
        this.actions = actions;
        this.entries = List.of(entry);
    }
    
    public static ClientboundPlayerInfoUpdatePacket createPlayerInitializing(final Collection<ServerPlayer> players) {
        final EnumSet<Action> set = EnumSet.of(Action.ADD_PLAYER, new Action[] { Action.INITIALIZE_CHAT, Action.UPDATE_GAME_MODE, Action.UPDATE_LISTED, Action.UPDATE_LATENCY, Action.UPDATE_DISPLAY_NAME, Action.UPDATE_HAT, Action.UPDATE_LIST_ORDER });
        return new ClientboundPlayerInfoUpdatePacket(set, players);
    }
    
    public static ClientboundPlayerInfoUpdatePacket createPlayerInitializing(final Collection<ServerPlayer> players, final ServerPlayer forPlayer) {
        final EnumSet<Action> enumSet = EnumSet.of(Action.ADD_PLAYER, new Action[] { Action.INITIALIZE_CHAT, Action.UPDATE_GAME_MODE, Action.UPDATE_LISTED, Action.UPDATE_LATENCY, Action.UPDATE_DISPLAY_NAME, Action.UPDATE_HAT, Action.UPDATE_LIST_ORDER });
        final List<Entry> entries = new ArrayList<Entry>(players.size());
        final CraftPlayer bukkitEntity = forPlayer.getBukkitEntity();
        for (final ServerPlayer player : players) {
            entries.add(new Entry(player, bukkitEntity.isListed(player.getBukkitEntity())));
        }
        return new ClientboundPlayerInfoUpdatePacket(enumSet, entries);
    }
    
    public static ClientboundPlayerInfoUpdatePacket createSinglePlayerInitializing(final ServerPlayer player, final boolean listed) {
        final EnumSet<Action> enumSet = EnumSet.of(Action.ADD_PLAYER, new Action[] { Action.INITIALIZE_CHAT, Action.UPDATE_GAME_MODE, Action.UPDATE_LISTED, Action.UPDATE_LATENCY, Action.UPDATE_DISPLAY_NAME, Action.UPDATE_HAT, Action.UPDATE_LIST_ORDER });
        final List<Entry> entries = List.of(new Entry(player, listed));
        return new ClientboundPlayerInfoUpdatePacket(enumSet, entries);
    }
    
    public static ClientboundPlayerInfoUpdatePacket updateListed(final UUID playerInfoId, final boolean listed) {
        final EnumSet<Action> enumSet = EnumSet.of(Action.UPDATE_LISTED);
        return new ClientboundPlayerInfoUpdatePacket(enumSet, new Entry(playerInfoId, listed));
    }
    
    private ClientboundPlayerInfoUpdatePacket(final RegistryFriendlyByteBuf buffer) {
        this.actions = buffer.readEnumSet(Action.class);
        this.entries = buffer.readList(buffer1 -> {
            final EntryBuilder entryBuilder = new EntryBuilder(buffer1.readUUID());
            this.actions.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Action action = iterator.next();
                action.reader.read(entryBuilder, (RegistryFriendlyByteBuf)buffer1);
            }
            return entryBuilder.build();
        });
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeEnumSet(this.actions, Action.class);
        buffer.writeCollection(this.entries, (buffer1, entry) -> {
            buffer1.writeUUID(entry.profileId());
            this.actions.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Action action = iterator.next();
                action.writer.write((RegistryFriendlyByteBuf)buffer1, entry);
            }
        });
    }
    
    @Override
    public PacketType<ClientboundPlayerInfoUpdatePacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_INFO_UPDATE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handlePlayerInfoUpdate(this);
    }
    
    public EnumSet<Action> actions() {
        return this.actions;
    }
    
    public List<Entry> entries() {
        return this.entries;
    }
    
    public List<Entry> newEntries() {
        return this.actions.contains(Action.ADD_PLAYER) ? this.entries : List.of();
    }
    
    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("actions", (Object)this.actions).add("entries", (Object)this.entries).toString();
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPlayerInfoUpdatePacket::write, ClientboundPlayerInfoUpdatePacket::new);
    }
    
    public enum Action
    {
        ADD_PLAYER((entryBuilder, buffer) -> {
            final String string = ByteBufCodecs.PLAYER_NAME.decode(buffer);
            final PropertyMap propertyMap = ByteBufCodecs.GAME_PROFILE_PROPERTIES.decode(buffer);
            entryBuilder.profile = new GameProfile(entryBuilder.profileId, string, propertyMap);
            return;
        }, (buffer, entry) -> {
            final GameProfile gameProfile = Objects.requireNonNull(entry.profile());
            ByteBufCodecs.PLAYER_NAME.encode(buffer, gameProfile.name());
            ByteBufCodecs.GAME_PROFILE_PROPERTIES.encode(buffer, gameProfile.properties());
            return;
        }), 
        INITIALIZE_CHAT((entryBuilder, buffer) -> entryBuilder.chatSession = buffer.readNullable(RemoteChatSession.Data::read), (buffer, entry) -> {
            RemoteChatSession.Data chatSession = entry.chatSession;
            if (chatSession != null && chatSession.profilePublicKey().hasExpired()) {
                chatSession = null;
            }
            buffer.writeNullable(chatSession, RemoteChatSession.Data::write);
            return;
        }), 
        UPDATE_GAME_MODE((entryBuilder, buffer) -> entryBuilder.gameMode = GameType.byId(buffer.readVarInt()), (buffer, entry) -> buffer.writeVarInt(entry.gameMode().getId())), 
        UPDATE_LISTED((entryBuilder, buffer) -> entryBuilder.listed = buffer.readBoolean(), (buffer, entry) -> buffer.writeBoolean(entry.listed())), 
        UPDATE_LATENCY((entryBuilder, buffer) -> entryBuilder.latency = buffer.readVarInt(), (buffer, entry) -> buffer.writeVarInt(entry.latency())), 
        UPDATE_DISPLAY_NAME((entryBuilder, buffer) -> entryBuilder.displayName = FriendlyByteBuf.readNullable(buffer, ComponentSerialization.TRUSTED_STREAM_CODEC), (buffer, entry) -> FriendlyByteBuf.writeNullable(buffer, entry.displayName(), ComponentSerialization.TRUSTED_STREAM_CODEC)), 
        UPDATE_LIST_ORDER((entryBuilder, buffer) -> entryBuilder.listOrder = buffer.readVarInt(), (buffer, entry) -> buffer.writeVarInt(entry.listOrder)), 
        UPDATE_HAT((entryBuilder, buffer) -> entryBuilder.showHat = buffer.readBoolean(), (buffer, entry) -> buffer.writeBoolean(entry.showHat));
        
        final Reader reader;
        final Writer writer;
        
        private Action(final Reader reader, final Writer writer) {
            this.reader = reader;
            this.writer = writer;
        }
        
        public interface Reader
        {
            void read(final EntryBuilder p0, final RegistryFriendlyByteBuf p1);
        }
        
        public interface Writer
        {
            void write(final RegistryFriendlyByteBuf p0, final Entry p1);
        }
    }
    
    record Entry(UUID profileId, GameProfile profile, boolean listed, int latency, GameType gameMode, Component displayName, boolean showHat, int listOrder, RemoteChatSession.Data chatSession) {
        public Entry(final ServerPlayer player) {
            this(player, true);
        }
        
        Entry(final ServerPlayer player, final boolean listed) {
            this(player.getUUID(), player.getGameProfile(), listed, player.connection.latency(), player.gameMode(), player.getTabListDisplayName(), player.isModelPartShown(PlayerModelPart.HAT), player.getTabListOrder(), Optionull.map(player.getChatSession(), RemoteChatSession::asData));
        }
        
        Entry(final UUID profileId, final boolean listed) {
            this(profileId, null, listed, 0, GameType.DEFAULT_MODE, null, true, 0, null);
        }
    }
    
    static class EntryBuilder
    {
        final UUID profileId;
        GameProfile profile;
        boolean listed;
        int latency;
        GameType gameMode;
        Component displayName;
        boolean showHat;
        int listOrder;
        RemoteChatSession.Data chatSession;
        
        EntryBuilder(final UUID profileId) {
            this.gameMode = GameType.DEFAULT_MODE;
            this.profileId = profileId;
        }
        
        Entry build() {
            return new Entry(this.profileId, this.profile, this.listed, this.latency, this.gameMode, this.displayName, this.showHat, this.listOrder, this.chatSession);
        }
    }
}
