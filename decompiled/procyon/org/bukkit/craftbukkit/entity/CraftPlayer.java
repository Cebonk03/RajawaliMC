// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.metadata.MetadataStoreBase;
import it.unimi.dsi.fastutil.shorts.ShortArraySet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.nbt.CompoundTag;
import gg.hoplite.silvera.potion.RegenerationEffectProperties;
import org.jetbrains.annotations.NotNull;
import com.mojang.authlib.properties.Property;
import io.papermc.paper.connection.PlayerGameConnection;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.entity.Item;
import com.google.common.collect.ImmutableList;
import io.papermc.paper.entity.PaperPlayerGiveResult;
import io.papermc.paper.entity.PlayerGiveResult;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.bukkit.EntityEffect;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import org.bukkit.Chunk;
import io.papermc.paper.FeatureHooks;
import net.minecraft.util.Util;
import net.kyori.adventure.pointer.Pointers;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.inventory.ItemType;
import net.kyori.adventure.inventory.Book;
import net.minecraft.world.item.component.WrittenBookContent;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.sound.SoundStop;
import net.minecraft.util.RandomSource;
import java.util.OptionalLong;
import java.util.function.BiConsumer;
import net.minecraft.world.phys.Vec3;
import net.kyori.adventure.bossbar.BossBarImplementation;
import io.papermc.paper.adventure.BossBarImplementationImpl;
import net.kyori.adventure.title.TitlePart;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.kyori.adventure.chat.ChatType;
import net.minecraft.network.protocol.game.ClientboundDeleteChatPacket;
import net.minecraft.network.chat.MessageSignature;
import net.kyori.adventure.chat.SignedMessage;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import java.util.Locale;
import org.bukkit.Bukkit;
import net.minecraft.server.PlayerAdvancements;
import org.bukkit.craftbukkit.advancement.CraftAdvancementProgress;
import org.bukkit.craftbukkit.advancement.CraftAdvancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.advancement.Advancement;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.bukkit.craftbukkit.CraftParticle;
import org.bukkit.Particle;
import net.minecraft.world.food.FoodData;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import org.bukkit.scoreboard.Scoreboard;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.kyori.adventure.util.TriState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.bukkit.inventory.InventoryView;
import org.bukkit.metadata.MetadataValue;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import io.papermc.paper.dialog.PaperDialog;
import io.papermc.paper.dialog.Dialog;
import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.util.MonkeyBars;
import net.kyori.adventure.resource.ResourcePackCallback;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import com.google.common.io.BaseEncoding;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.bukkit.conversations.ConversationCanceller;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.conversations.ManuallyAbandonedConversationCanceller;
import org.bukkit.conversations.Conversation;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.LinkedHashMap;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import org.bukkit.event.player.PlayerShowEntityEvent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.server.level.ChunkMap;
import org.bukkit.event.player.PlayerHideEntityEvent;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.core.component.DataComponents;
import java.util.function.Function;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import net.minecraft.world.level.GameType;
import org.bukkit.GameMode;
import net.minecraft.server.players.UserWhiteListEntry;
import org.bukkit.ban.IpBanList;
import java.net.InetAddress;
import java.time.temporal.TemporalAmount;
import java.time.Duration;
import java.time.Instant;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.BanEntry;
import java.util.Date;
import org.bukkit.BanList;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.player.PlayerExpCooldownChangeEvent;
import org.bukkit.WeatherType;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.entity.EntityType;
import org.bukkit.craftbukkit.CraftStatistic;
import org.bukkit.Statistic;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import com.google.common.collect.ImmutableSet;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.CraftInput;
import org.bukkit.Input;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.entity.EnderPearl;
import com.destroystokyo.paper.event.player.PlayerSetSpawnEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.event.player.PlayerTeleportEvent;
import io.papermc.paper.entity.LookAnchor;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.imaginefun.paperif.event.player.PlayerSendCustomChatCompletionsEvent;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import org.bukkit.craftbukkit.CraftServerLinks;
import org.bukkit.ServerLinks;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import org.bukkit.craftbukkit.map.RenderData;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.map.MapCursor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.bukkit.craftbukkit.map.CraftMapView;
import org.bukkit.map.MapView;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import org.bukkit.WorldBorder;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import com.mojang.datafixers.util.Pair;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.LivingEntity;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.block.TileState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.block.CraftSign;
import org.bukkit.DyeColor;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import org.bukkit.event.Event;
import net.imaginefun.paperif.event.player.PlayerRefreshEvent;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import it.unimi.dsi.fastutil.shorts.Short2ObjectArrayMap;
import io.papermc.paper.util.MCUtil;
import net.minecraft.world.level.block.state.BlockState;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import net.minecraft.core.SectionPos;
import io.papermc.paper.math.Position;
import org.bukkit.block.data.BlockData;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftEffect;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import org.bukkit.Effect;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import org.bukkit.SoundCategory;
import org.bukkit.Sound;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.bukkit.Note;
import org.bukkit.Instrument;
import org.bukkit.command.CommandSender;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.world.level.storage.LevelData;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.Location;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import java.util.Collection;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import com.destroystokyo.paper.PaperSkinParts;
import net.minecraft.world.entity.Avatar;
import com.destroystokyo.paper.ClientOption;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.event.player.PlayerKickEvent;
import org.spigotmc.AsyncCatcher;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import io.papermc.paper.adventure.DisplayNames;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import com.destroystokyo.paper.Title;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.ChatColor;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import com.google.common.base.Preconditions;
import java.util.concurrent.CompletableFuture;
import org.bukkit.NamespacedKey;
import java.net.SocketAddress;
import com.mojang.authlib.GameProfile;
import org.bukkit.OfflinePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import java.util.Iterator;
import java.util.Collections;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.minecraft.world.entity.Entity;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.HashMap;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.CraftServer;
import gg.hoplite.silvera.profile.SilveraSkinProfile;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboard;
import net.minecraft.world.level.border.BorderChangeListener;
import org.bukkit.craftbukkit.CraftWorldBorder;
import java.util.WeakHashMap;
import org.bukkit.plugin.Plugin;
import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.UUID;
import java.util.Map;
import org.bukkit.craftbukkit.conversations.ConversationTracker;
import net.kyori.adventure.pointer.PointersSupplier;
import org.slf4j.Logger;
import org.bukkit.craftbukkit.CraftOfflinePlayer;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import io.papermc.paper.connection.PluginMessageBridgeImpl;
import org.bukkit.entity.Player;

@DelegateDeserialization(CraftOfflinePlayer.class)
public class CraftPlayer extends CraftHumanEntity implements Player, PluginMessageBridgeImpl
{
    private static final Logger LOGGER;
    private static final PointersSupplier<Player> POINTERS_SUPPLIER;
    private long firstPlayed;
    private long lastPlayed;
    private boolean hasPlayedBefore;
    private final ConversationTracker conversationTracker;
    private final Map<UUID, Set<WeakReference<Plugin>>> invertedVisibilityEntities;
    private final Set<UUID> unlistedEntities;
    private static final WeakHashMap<Plugin, WeakReference<Plugin>> pluginWeakReferences;
    private int hash;
    private double health;
    private boolean scaledHealth;
    private double healthScale;
    private CraftWorldBorder clientWorldBorder;
    private BorderChangeListener clientWorldBorderListener;
    private long lastSaveTime;
    private CraftScoreboard scoreboardOverride;
    private Component playerListHeader;
    private Component playerListFooter;
    private Set<BossBar> activeBossBars;
    private final Player.Spigot spigot;
    private SilveraSkinProfile originalAppearance;
    private SilveraSkinProfile disguise;
    
    public CraftPlayer(final CraftServer server, final ServerPlayer entity) {
        super(server, entity);
        this.firstPlayed = 0L;
        this.lastPlayed = 0L;
        this.hasPlayedBefore = false;
        this.conversationTracker = new ConversationTracker();
        this.invertedVisibilityEntities = new HashMap<UUID, Set<WeakReference<Plugin>>>();
        this.unlistedEntities = new HashSet<UUID>();
        this.hash = 0;
        this.health = 20.0;
        this.scaledHealth = false;
        this.healthScale = 20.0;
        this.clientWorldBorder = null;
        this.clientWorldBorderListener = this.createWorldBorderListener();
        this.spigot = new Player.Spigot() {
            @Override
            public InetSocketAddress getRawAddress() {
                return (InetSocketAddress)CraftPlayer.this.getHandle().connection.getRawAddress();
            }
            
            @Override
            public void respawn() {
                if (CraftPlayer.this.getHealth() <= 0.0 && CraftPlayer.this.isOnline()) {
                    CraftPlayer.this.server.getServer().getPlayerList().respawn(CraftPlayer.this.getHandle(), false, net.minecraft.world.entity.Entity.RemovalReason.KILLED, PlayerRespawnEvent.RespawnReason.PLUGIN);
                    CraftPlayer.this.getHandle().connection.restartClientLoadTimerAfterRespawn();
                }
            }
            
            @Override
            public Set<Player> getHiddenPlayers() {
                final Set<Player> ret = new HashSet<Player>();
                for (final Player player : CraftPlayer.this.getServer().getOnlinePlayers()) {
                    if (!CraftPlayer.this.canSee(player)) {
                        ret.add(player);
                    }
                }
                return Collections.unmodifiableSet((Set<? extends Player>)ret);
            }
            
            @Override
            public void sendMessage(final BaseComponent component) {
                this.sendMessage(new BaseComponent[] { component });
            }
            
            @Override
            public void sendMessage(final BaseComponent... components) {
                this.sendMessage(ChatMessageType.SYSTEM, components);
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent component) {
                this.sendMessage(ChatMessageType.CHAT, sender, component);
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent... components) {
                this.sendMessage(ChatMessageType.CHAT, sender, components);
            }
            
            @Override
            public void sendMessage(final ChatMessageType position, final BaseComponent component) {
                this.sendMessage(position, new BaseComponent[] { component });
            }
            
            @Override
            public void sendMessage(final ChatMessageType position, final BaseComponent... components) {
                this.sendMessage(position, (UUID)null, components);
            }
            
            @Override
            public void sendMessage(final ChatMessageType position, final UUID sender, final BaseComponent component) {
                this.sendMessage(position, sender, new BaseComponent[] { component });
            }
            
            @Override
            public void sendMessage(final ChatMessageType position, final UUID sender, final BaseComponent... components) {
                if (CraftPlayer.this.getHandle().connection == null) {
                    return;
                }
                CraftPlayer.this.getHandle().connection.send(new ClientboundSystemChatPacket(components, position == ChatMessageType.ACTION_BAR));
            }
            
            @Override
            public int getPing() {
                return CraftPlayer.this.getPing();
            }
        };
        this.firstPlayed = System.currentTimeMillis();
    }
    
    @Override
    public ServerPlayer getHandle() {
        return (ServerPlayer)super.entity;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof final OfflinePlayer other) {
            return this.getUniqueId().equals(other.getUniqueId());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        if (this.hash == 0 || this.hash == 485) {
            this.hash = 485 + this.getUniqueId().hashCode();
        }
        return this.hash;
    }
    
    public GameProfile getProfile() {
        return this.getHandle().getGameProfile();
    }
    
    @Override
    public void remove() {
        if (this.getHandle().getClass().equals(ServerPlayer.class)) {
            throw new UnsupportedOperationException(String.format("Cannot remove player %s, use Player#kickPlayer(String) instead.", this.getName()));
        }
        super.remove();
    }
    
    @Override
    public boolean isOp() {
        return super.server.getHandle().isOp(this.getHandle().nameAndId());
    }
    
    @Override
    public void setOp(final boolean value) {
        if (value == this.isOp()) {
            return;
        }
        if (value) {
            super.server.getHandle().op(this.getHandle().nameAndId());
        }
        else {
            super.server.getHandle().deop(this.getHandle().nameAndId());
        }
        super.perm.recalculatePermissions();
    }
    
    @Override
    public boolean isOnline() {
        return super.server.getPlayer(this.getUniqueId()) != null;
    }
    
    @Override
    public boolean isConnected() {
        return !this.getHandle().hasDisconnected();
    }
    
    @Override
    public InetSocketAddress getAddress() {
        if (this.getHandle().connection == null) {
            return null;
        }
        final SocketAddress addr = this.getHandle().connection.getRemoteAddress();
        if (addr instanceof final InetSocketAddress inetSocketAddress) {
            return inetSocketAddress;
        }
        return null;
    }
    
    @Override
    public InetSocketAddress getHAProxyAddress() {
        if (this.getHandle().connection == null) {
            return null;
        }
        final SocketAddress haProxyAddress = this.getHandle().connection.connection.haProxyAddress;
        InetSocketAddress inetSocketAddress2;
        if (haProxyAddress instanceof final InetSocketAddress inetSocketAddress3) {
            final InetSocketAddress inetSocketAddress = inetSocketAddress2 = inetSocketAddress3;
        }
        else {
            inetSocketAddress2 = null;
        }
        return inetSocketAddress2;
    }
    
    @Override
    public boolean isTransferred() {
        return this.getHandle().connection.playerGameConnection.isTransferred();
    }
    
    @Override
    public CompletableFuture<byte[]> retrieveCookie(final NamespacedKey key) {
        return this.getHandle().connection.playerGameConnection.retrieveCookie(key);
    }
    
    @Override
    public void storeCookie(final NamespacedKey key, final byte[] value) {
        this.getHandle().connection.playerGameConnection.storeCookie(key, value);
    }
    
    @Override
    public void transfer(final String host, final int port) {
        this.getHandle().connection.playerGameConnection.transfer(host, port);
    }
    
    @Override
    public int getProtocolVersion() {
        if (this.getHandle().connection == null) {
            return -1;
        }
        return this.getHandle().connection.connection.protocolVersion;
    }
    
    @Override
    public InetSocketAddress getVirtualHost() {
        if (this.getHandle().connection == null) {
            return null;
        }
        return this.getHandle().connection.connection.virtualHost;
    }
    
    @Override
    public double getEyeHeight(final boolean ignorePose) {
        if (ignorePose) {
            return 1.62;
        }
        return this.getEyeHeight();
    }
    
    @Override
    public void sendRawMessage(final String message) {
        this.sendRawMessage(null, message);
    }
    
    @Override
    public void sendRawMessage(final UUID sender, final String message) {
        Preconditions.checkArgument(message != null, (Object)"message cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        for (final net.minecraft.network.chat.Component component : CraftChatMessage.fromString(message)) {
            this.getHandle().sendSystemMessage(component);
        }
    }
    
    @Override
    public void sendMessage(final String message) {
        if (!this.conversationTracker.isConversingModaly()) {
            this.sendRawMessage(message);
        }
    }
    
    @Override
    public void sendMessage(final String... messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    @Override
    public void sendMessage(final UUID sender, final String message) {
        if (!this.conversationTracker.isConversingModaly()) {
            this.sendRawMessage(sender, message);
        }
    }
    
    @Override
    public void sendMessage(final UUID sender, final String... messages) {
        for (final String message : messages) {
            this.sendMessage(sender, message);
        }
    }
    
    @Deprecated
    @Override
    public void sendActionBar(final BaseComponent[] message) {
        if (this.getHandle().connection == null || message == null) {
            return;
        }
        final ClientboundSetActionBarTextPacket packet = new ClientboundSetActionBarTextPacket(CraftChatMessage.bungeeToVanilla(message));
        this.getHandle().connection.send(packet);
    }
    
    @Deprecated
    @Override
    public void sendActionBar(final String message) {
        if (this.getHandle().connection == null || message == null || message.isEmpty()) {
            return;
        }
        this.getHandle().connection.send(new ClientboundSetActionBarTextPacket(CraftChatMessage.fromStringOrNull(message)));
    }
    
    @Deprecated
    @Override
    public void sendActionBar(final char alternateChar, final String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        this.sendActionBar(ChatColor.translateAlternateColorCodes(alternateChar, message));
    }
    
    @Override
    public void setPlayerListHeaderFooter(final BaseComponent[] header, final BaseComponent[] footer) {
        if (header != null) {
            final String headerJson = CraftChatMessage.bungeeToJson(header);
            this.playerListHeader = GsonComponentSerializer.gson().deserialize((Object)headerJson);
        }
        else {
            this.playerListHeader = null;
        }
        if (footer != null) {
            final String footerJson = CraftChatMessage.bungeeToJson(footer);
            this.playerListFooter = GsonComponentSerializer.gson().deserialize((Object)footerJson);
        }
        else {
            this.playerListFooter = null;
        }
        this.updatePlayerListHeaderFooter();
    }
    
    @Override
    public void setPlayerListHeaderFooter(final BaseComponent header, final BaseComponent footer) {
        this.setPlayerListHeaderFooter((BaseComponent[])((header == null) ? null : new BaseComponent[] { header }), (BaseComponent[])((footer == null) ? null : new BaseComponent[] { footer }));
    }
    
    @Override
    public void setTitleTimes(final int fadeInTicks, final int stayTicks, final int fadeOutTicks) {
        this.getHandle().connection.send(new ClientboundSetTitlesAnimationPacket(fadeInTicks, stayTicks, fadeOutTicks));
    }
    
    @Override
    public void setSubtitle(final BaseComponent[] subtitle) {
        final ClientboundSetSubtitleTextPacket packet = new ClientboundSetSubtitleTextPacket(CraftChatMessage.bungeeToVanilla(subtitle));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void setSubtitle(final BaseComponent subtitle) {
        this.setSubtitle(new BaseComponent[] { subtitle });
    }
    
    @Override
    public void showTitle(final BaseComponent[] title) {
        final ClientboundSetTitleTextPacket packet = new ClientboundSetTitleTextPacket(CraftChatMessage.bungeeToVanilla(title));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void showTitle(final BaseComponent title) {
        this.showTitle(new BaseComponent[] { title });
    }
    
    @Override
    public void showTitle(final BaseComponent[] title, final BaseComponent[] subtitle, final int fadeInTicks, final int stayTicks, final int fadeOutTicks) {
        this.setTitleTimes(fadeInTicks, stayTicks, fadeOutTicks);
        this.setSubtitle(subtitle);
        this.showTitle(title);
    }
    
    @Override
    public void showTitle(final BaseComponent title, final BaseComponent subtitle, final int fadeInTicks, final int stayTicks, final int fadeOutTicks) {
        this.setTitleTimes(fadeInTicks, stayTicks, fadeOutTicks);
        this.setSubtitle(subtitle);
        this.showTitle(title);
    }
    
    @Override
    public void sendTitle(final Title title) {
        Preconditions.checkNotNull(title, (Object)"Title is null");
        this.setTitleTimes(title.getFadeIn(), title.getStay(), title.getFadeOut());
        this.setSubtitle((title.getSubtitle() == null) ? new BaseComponent[0] : title.getSubtitle());
        this.showTitle(title.getTitle());
    }
    
    @Override
    public void updateTitle(final Title title) {
        Preconditions.checkNotNull(title, (Object)"Title is null");
        this.setTitleTimes(title.getFadeIn(), title.getStay(), title.getFadeOut());
        if (title.getSubtitle() != null) {
            this.setSubtitle(title.getSubtitle());
        }
        this.showTitle(title.getTitle());
    }
    
    @Override
    public void hideTitle() {
        this.getHandle().connection.send(new ClientboundClearTitlesPacket(false));
    }
    
    @Override
    public String getDisplayName() {
        return DisplayNames.getLegacy(this);
    }
    
    @Override
    public void setDisplayName(final String name) {
        this.getHandle().adventure$displayName = ((name != null) ? LegacyComponentSerializer.legacySection().deserialize(name) : Component.text(this.getName()));
        this.getHandle().displayName = ((name == null) ? this.getName() : name);
    }
    
    @Override
    public void playerListName(final Component name) {
        this.getHandle().listName = ((name == null) ? null : PaperAdventure.asVanilla(name));
        if (this.getHandle().connection == null) {
            return;
        }
        for (final ServerPlayer player : super.server.getHandle().players) {
            if (player.getBukkitEntity().canSee(this)) {
                player.connection.send(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, this.getHandle()));
            }
        }
    }
    
    @Override
    public Component playerListName() {
        return (this.getHandle().listName == null) ? Component.text(this.getName()) : PaperAdventure.asAdventure(this.getHandle().listName);
    }
    
    @Override
    public Component playerListHeader() {
        return this.playerListHeader;
    }
    
    @Override
    public Component playerListFooter() {
        return this.playerListFooter;
    }
    
    @Override
    public String getPlayerListName() {
        return (this.getHandle().listName == null) ? this.getName() : CraftChatMessage.fromComponent(this.getHandle().listName);
    }
    
    @Override
    public void setPlayerListName(String name) {
        if (name == null) {
            name = this.getName();
        }
        this.getHandle().listName = (name.equals(this.getName()) ? null : CraftChatMessage.fromStringOrNull(name));
        if (this.getHandle().connection == null) {
            return;
        }
        for (final ServerPlayer player : super.server.getHandle().players) {
            if (player.getBukkitEntity().canSee(this)) {
                player.connection.send(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, this.getHandle()));
            }
        }
    }
    
    @Override
    public int getPlayerListOrder() {
        return this.getHandle().listOrder;
    }
    
    @Override
    public void setPlayerListOrder(final int order) {
        Preconditions.checkArgument(order >= 0, (Object)"order cannot be negative");
        this.getHandle().listOrder = order;
        if (this.getHandle().connection == null) {
            return;
        }
        for (final ServerPlayer player : super.server.getHandle().players) {
            if (player.getBukkitEntity().canSee(this)) {
                player.connection.send(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER, this.getHandle()));
            }
        }
    }
    
    @Override
    public String getPlayerListHeader() {
        return (this.playerListHeader == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.playerListHeader);
    }
    
    @Override
    public String getPlayerListFooter() {
        return (this.playerListFooter == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.playerListFooter);
    }
    
    @Override
    public void setPlayerListHeader(final String header) {
        this.playerListHeader = ((header == null) ? null : LegacyComponentSerializer.legacySection().deserialize(header));
        this.updatePlayerListHeaderFooter();
    }
    
    @Override
    public void setPlayerListFooter(final String footer) {
        this.playerListFooter = ((footer == null) ? null : LegacyComponentSerializer.legacySection().deserialize(footer));
        this.updatePlayerListHeaderFooter();
    }
    
    @Override
    public void setPlayerListHeaderFooter(final String header, final String footer) {
        this.playerListHeader = ((header == null) ? null : LegacyComponentSerializer.legacySection().deserialize(header));
        this.playerListFooter = ((footer == null) ? null : LegacyComponentSerializer.legacySection().deserialize(footer));
        this.updatePlayerListHeaderFooter();
    }
    
    private void updatePlayerListHeaderFooter() {
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundTabListPacket packet = new ClientboundTabListPacket(PaperAdventure.asVanillaNullToEmpty(this.playerListHeader), PaperAdventure.asVanillaNullToEmpty(this.playerListFooter));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void kickPlayer(final String message) {
        AsyncCatcher.catchOp("player kick");
        this.getHandle().connection.disconnect(CraftChatMessage.fromStringOrEmpty(message, true), PlayerKickEvent.Cause.PLUGIN);
    }
    
    @Override
    public void kick(final Component message, final PlayerKickEvent.Cause cause) {
        AsyncCatcher.catchOp("player kick");
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        if (connection != null) {
            connection.disconnect((message == null) ? Component.empty() : message, cause);
        }
    }
    
    @Override
    public <T> T getClientOption(final ClientOption<T> type) {
        if (ClientOption.SKIN_PARTS == type) {
            return type.getType().cast(new PaperSkinParts(this.getHandle().getEntityData().get(Avatar.DATA_PLAYER_MODE_CUSTOMISATION)));
        }
        if (ClientOption.CHAT_COLORS_ENABLED == type) {
            return type.getType().cast(this.getHandle().canChatInColor());
        }
        if (ClientOption.CHAT_VISIBILITY == type) {
            return type.getType().cast(ClientOption.ChatVisibility.valueOf(this.getHandle().getChatVisibility().name()));
        }
        if (ClientOption.LOCALE == type) {
            return type.getType().cast(this.getLocale());
        }
        if (ClientOption.MAIN_HAND == type) {
            return type.getType().cast(this.getMainHand());
        }
        if (ClientOption.VIEW_DISTANCE == type) {
            return type.getType().cast(this.getClientViewDistance());
        }
        if (ClientOption.TEXT_FILTERING_ENABLED == type) {
            return type.getType().cast(this.getHandle().isTextFilteringEnabled());
        }
        if (ClientOption.ALLOW_SERVER_LISTINGS == type) {
            return type.getType().cast(this.getHandle().allowsListing());
        }
        if (ClientOption.PARTICLE_VISIBILITY == type) {
            return type.getType().cast(ClientOption.ParticleVisibility.valueOf(this.getHandle().particleStatus.name()));
        }
        throw new RuntimeException("Unknown settings type");
    }
    
    @Override
    public void sendOpLevel(final byte level) {
        Preconditions.checkArgument(level >= PermissionLevel.ALL.id() && level <= PermissionLevel.OWNERS.id(), "Level must be within [%s, %s]", PermissionLevel.ALL.id(), PermissionLevel.OWNERS.id());
        super.server.getServer().getPlayerList().sendPlayerPermissionLevel(this.getHandle(), LevelBasedPermissionSet.forLevel(PermissionLevel.byId(level)), false);
    }
    
    @Override
    public void addAdditionalChatCompletions(final Collection<String> completions) {
        this.getHandle().connection.send(new ClientboundCustomChatCompletionsPacket(ClientboundCustomChatCompletionsPacket.Action.ADD, new ArrayList<String>(completions)));
    }
    
    @Override
    public void removeAdditionalChatCompletions(final Collection<String> completions) {
        this.getHandle().connection.send(new ClientboundCustomChatCompletionsPacket(ClientboundCustomChatCompletionsPacket.Action.REMOVE, new ArrayList<String>(completions)));
    }
    
    @Override
    public void setCompassTarget(final Location loc) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundSetDefaultSpawnPositionPacket(LevelData.RespawnData.of(((CraftWorld)loc.getWorld()).getHandle().dimension(), CraftLocation.toBlockPosition(loc), loc.getYaw(), loc.getPitch())));
    }
    
    @Override
    public Location getCompassTarget() {
        return this.getHandle().compassTarget;
    }
    
    @Override
    public void chat(final String msg) {
        Preconditions.checkArgument(msg != null, (Object)"msg cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        if (ServerGamePacketListenerImpl.isChatMessageIllegal(msg)) {
            this.getHandle().connection.disconnect(net.minecraft.network.chat.Component.translatable("multiplayer.disconnect.illegal_characters"), PlayerKickEvent.Cause.ILLEGAL_CHARACTERS);
        }
        else if (msg.startsWith("/")) {
            this.getHandle().connection.handleCommand(msg);
        }
        else {
            final PlayerChatMessage playerChatMessage = PlayerChatMessage.system(msg).withUnsignedContent(net.minecraft.network.chat.Component.literal(msg));
            this.getHandle().connection.chat(msg, playerChatMessage, false);
        }
    }
    
    @Override
    public boolean performCommand(final String command) {
        Preconditions.checkArgument(command != null, (Object)"command cannot be null");
        return super.server.dispatchCommand(this, command);
    }
    
    @Override
    public void playNote(final Location loc, final Instrument instrument, final Note note) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(instrument != null, (Object)"Instrument cannot be null");
        Preconditions.checkArgument(note != null, (Object)"Note cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        final Sound instrumentSound = instrument.getSound();
        if (instrumentSound == null) {
            return;
        }
        final NoteBlockInstrument noteBlockInstrument = CraftBlockData.toNMS(instrument, NoteBlockInstrument.class);
        final float pitch = noteBlockInstrument.isTunable() ? note.getPitch() : 1.0f;
        this.getHandle().connection.send(new ClientboundSoundPacket(CraftSound.bukkitToMinecraftHolder(instrumentSound), SoundSource.RECORDS, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), 3.0f, pitch, this.getHandle().getRandom().nextLong()));
    }
    
    @Override
    public void playSound(final Location loc, final Sound sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Location loc, final String sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Location loc, final Sound sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        if (loc == null || sound == null || category == null || this.getHandle().connection == null) {
            return;
        }
        this.playSound0(loc, CraftSound.bukkitToMinecraftHolder(sound), SoundSource.valueOf(category.name()), volume, pitch, seed);
    }
    
    @Override
    public void playSound(final Location loc, final String sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        if (loc == null || sound == null || category == null || this.getHandle().connection == null) {
            return;
        }
        this.playSound0(loc, Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))), SoundSource.valueOf(category.name()), volume, pitch, seed);
    }
    
    private void playSound0(final Location loc, final Holder<SoundEvent> soundEffectHolder, final SoundSource categoryNMS, final float volume, final float pitch, final long seed) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundSoundPacket packet = new ClientboundSoundPacket(soundEffectHolder, categoryNMS, loc.getX(), loc.getY(), loc.getZ(), volume, pitch, seed);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void playSound(final Entity entity, final Sound sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Entity entity, final String sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Entity entity, final Sound sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        if (!(entity instanceof CraftEntity) || sound == null || category == null || this.getHandle().connection == null) {
            return;
        }
        this.playSound0(entity, CraftSound.bukkitToMinecraftHolder(sound), SoundSource.valueOf(category.name()), volume, pitch, seed);
    }
    
    @Override
    public void playSound(final Entity entity, final String sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        if (!(entity instanceof CraftEntity) || sound == null || category == null || this.getHandle().connection == null) {
            return;
        }
        this.playSound0(entity, Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))), SoundSource.valueOf(category.name()), volume, pitch, seed);
    }
    
    private void playSound0(final Entity entity, final Holder<SoundEvent> soundEffectHolder, final SoundSource categoryNMS, final float volume, final float pitch, final long seed) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        Preconditions.checkArgument(soundEffectHolder != null, (Object)"Holder of SoundEffect cannot be null");
        Preconditions.checkArgument(categoryNMS != null, (Object)"SoundCategory cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        if (entity instanceof final CraftEntity craftEntity) {
            final ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(soundEffectHolder, categoryNMS, craftEntity.getHandle(), volume, pitch, seed);
            this.getHandle().connection.send(packet);
        }
    }
    
    @Override
    public void stopSound(final String sound, final SoundCategory category) {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundStopSoundPacket(Identifier.parse(sound), (category == null) ? SoundSource.MASTER : SoundSource.valueOf(category.name())));
    }
    
    @Override
    public void stopSound(final SoundCategory category) {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundStopSoundPacket(null, SoundSource.valueOf(category.name())));
    }
    
    @Override
    public void stopAllSounds() {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundStopSoundPacket(null, null));
    }
    
    @Override
    public void playEffect(final Location loc, final Effect effect, final int data) {
        Preconditions.checkArgument(effect != null, (Object)"Effect cannot be null");
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        final int packetData = effect.getId();
        final ClientboundLevelEventPacket packet = new ClientboundLevelEventPacket(packetData, CraftLocation.toBlockPosition(loc), data, false);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public <T> void playEffect(final Location loc, final Effect effect, final T data) {
        Preconditions.checkArgument(effect != null, (Object)"Effect cannot be null");
        if (data != null) {
            Preconditions.checkArgument(effect.getData() != null, "Effect.%s does not have a valid Data", effect);
            Preconditions.checkArgument(effect.isApplicable(data), "%s data cannot be used for the %s effect", data.getClass().getName(), effect);
        }
        else {
            Preconditions.checkArgument(effect.getData() == null || effect == Effect.ELECTRIC_SPARK, "Wrong kind of data for the %s effect", effect);
        }
        final int datavalue = CraftEffect.getDataValue(effect, data);
        this.playEffect(loc, effect, datavalue);
    }
    
    @Override
    public boolean breakBlock(final Block block) {
        Preconditions.checkArgument(block != null, (Object)"Block cannot be null");
        Preconditions.checkArgument(block.getWorld().equals(this.getWorld()), (Object)"Cannot break blocks across worlds");
        return this.getHandle().gameMode.destroyBlock(new BlockPos(block.getX(), block.getY(), block.getZ()));
    }
    
    @Override
    public void sendBlockChange(final Location loc, final Material material, final byte data) {
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(CraftLocation.toBlockPosition(loc), CraftMagicNumbers.getBlock(material, data));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void sendBlockChange(final Location loc, final BlockData block) {
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(CraftLocation.toBlockPosition(loc), ((CraftBlockData)block).getState());
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void sendMultiBlockChange(final Map<? extends Position, BlockData> blockChanges) {
        if (this.getHandle().connection == null) {
            return;
        }
        final Map<SectionPos, Short2ObjectMap<BlockState>> sectionMap = new HashMap<SectionPos, Short2ObjectMap<BlockState>>();
        for (final Map.Entry<? extends Position, BlockData> entry : blockChanges.entrySet()) {
            final BlockData blockData = entry.getValue();
            final BlockPos blockPos = MCUtil.toBlockPos((Position)entry.getKey());
            final SectionPos sectionPos = SectionPos.of(blockPos);
            final Short2ObjectMap<BlockState> sectionData = sectionMap.computeIfAbsent(sectionPos, key -> new Short2ObjectArrayMap());
            sectionData.put(SectionPos.sectionRelativePos(blockPos), ((CraftBlockData)blockData).getState());
        }
        for (final Map.Entry<SectionPos, Short2ObjectMap<BlockState>> entry2 : sectionMap.entrySet()) {
            final SectionPos sectionPos2 = entry2.getKey();
            final Short2ObjectMap<BlockState> blockData2 = entry2.getValue();
            final ClientboundSectionBlocksUpdatePacket packet = new ClientboundSectionBlocksUpdatePacket(sectionPos2, blockData2);
            this.getHandle().connection.send(packet);
        }
    }
    
    @Override
    public void sendBlockChanges(final Collection<org.bukkit.block.BlockState> blocks) {
        Preconditions.checkArgument(blocks != null, (Object)"blocks must not be null");
        if (this.getHandle().connection == null || blocks.isEmpty()) {
            return;
        }
        final Map<SectionPos, ChunkSectionChanges> changes = new HashMap<SectionPos, ChunkSectionChanges>();
        for (final org.bukkit.block.BlockState state : blocks) {
            final CraftBlockState cstate = (CraftBlockState)state;
            final BlockPos pos = cstate.getPosition();
            final SectionPos sectionPosition = SectionPos.of(pos);
            final ChunkSectionChanges sectionChanges = changes.computeIfAbsent(sectionPosition, ignore -> new ChunkSectionChanges());
            sectionChanges.positions().add(SectionPos.sectionRelativePos(pos));
            sectionChanges.blockData().add(cstate.getHandle());
        }
        for (final Map.Entry<SectionPos, ChunkSectionChanges> entry : changes.entrySet()) {
            final ChunkSectionChanges chunkChanges = entry.getValue();
            final ClientboundSectionBlocksUpdatePacket packet = new ClientboundSectionBlocksUpdatePacket(entry.getKey(), chunkChanges.positions(), chunkChanges.blockData().toArray(BlockState[]::new));
            this.getHandle().connection.send(packet);
        }
    }
    
    public void refresh() {
        final List<ServerPlayer> players = super.server.getServer().getPlayerList().players;
        for (final ServerPlayer serverPlayer : players) {
            final CraftPlayer craftPlayer = serverPlayer.getBukkitEntity();
            craftPlayer.unregisterEntity(this.getHandle());
            craftPlayer.trackAndShowEntity(this);
        }
        super.server.getServer().getPlayerList().respawn(this.getHandle(), true, net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION, PlayerRespawnEvent.RespawnReason.PLUGIN);
        if (PlayerRefreshEvent.getHandlerList().getRegisteredListeners().length > 0) {
            this.getServer().getPluginManager().callEvent(new PlayerRefreshEvent(this));
        }
    }
    
    @Override
    public void sendBlockDamage(final Location loc, final float progress, final Entity source) {
        Preconditions.checkArgument(source != null, (Object)"source must not be null");
        this.sendBlockDamage(loc, progress, source.getEntityId());
    }
    
    @Override
    public void sendBlockDamage(final Location loc, final float progress, final int sourceId) {
        Preconditions.checkArgument(loc != null, (Object)"loc must not be null");
        Preconditions.checkArgument(progress >= 0.0 && progress <= 1.0, (Object)"progress must be between 0.0 and 1.0 (inclusive)");
        if (this.getHandle().connection == null) {
            return;
        }
        int stage = (int)(9.0f * progress);
        if (progress == 0.0f) {
            stage = -1;
        }
        final ClientboundBlockDestructionPacket packet = new ClientboundBlockDestructionPacket(sourceId, CraftLocation.toBlockPosition(loc), stage);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void sendSignChange(final Location loc, List<? extends Component> lines, final DyeColor dyeColor, final boolean hasGlowingText) {
        if (this.getHandle().connection == null) {
            return;
        }
        if (lines == null) {
            lines = new ArrayList<Component>(4);
        }
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(dyeColor != null, (Object)"DyeColor cannot be null");
        if (lines.size() < 4) {
            throw new IllegalArgumentException("Must have at least 4 lines");
        }
        final net.minecraft.network.chat.Component[] components = CraftSign.sanitizeLines(lines);
        this.sendSignChange0(components, loc, dyeColor, hasGlowingText);
    }
    
    @Override
    public void sendSignChange(final Location loc, final String[] lines) {
        this.sendSignChange(loc, lines, DyeColor.BLACK);
    }
    
    @Override
    public void sendSignChange(final Location loc, final String[] lines, final DyeColor dyeColor) {
        this.sendSignChange(loc, lines, dyeColor, false);
    }
    
    @Override
    public void sendSignChange(final Location loc, String[] lines, final DyeColor dyeColor, final boolean hasGlowingText) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(dyeColor != null, (Object)"DyeColor cannot be null");
        if (lines == null) {
            lines = new String[4];
        }
        Preconditions.checkArgument(lines.length >= 4, "Must have at least 4 lines (%s)", lines.length);
        if (this.getHandle().connection == null) {
            return;
        }
        final net.minecraft.network.chat.Component[] components = CraftSign.sanitizeLines(lines);
        this.sendSignChange0(components, loc, dyeColor, hasGlowingText);
    }
    
    private void sendSignChange0(final net.minecraft.network.chat.Component[] components, final Location loc, final DyeColor dyeColor, final boolean hasGlowingText) {
        final SignBlockEntity sign = new SignBlockEntity(CraftLocation.toBlockPosition(loc), Blocks.OAK_SIGN.defaultBlockState());
        SignText text = sign.getFrontText();
        text = text.setColor(net.minecraft.world.item.DyeColor.byId(dyeColor.getWoolData()));
        text = text.setHasGlowingText(hasGlowingText);
        for (int i = 0; i < components.length; ++i) {
            text = text.setMessage(i, components[i]);
        }
        sign.setText(text, true);
        this.getHandle().connection.send(new ClientboundBlockEntityDataPacket(sign.getBlockPos(), sign.getType(), sign.getUpdateTag(this.getHandle().registryAccess())));
    }
    
    @Override
    public void sendBlockUpdate(final Location location, final TileState tileState) throws IllegalArgumentException {
        Preconditions.checkArgument(location != null, (Object)"Location can not be null");
        Preconditions.checkArgument(tileState != null, (Object)"TileState can not be null");
        if (this.getHandle().connection == null) {
            return;
        }
        final CraftBlockEntityState<?> craftState = (CraftBlockEntityState<?>)tileState;
        this.getHandle().connection.send(craftState.getUpdatePacket(location));
    }
    
    @Override
    public void sendEquipmentChange(final LivingEntity entity, final EquipmentSlot slot, final ItemStack item) {
        this.sendEquipmentChange(entity, Collections.singletonMap(slot, item));
    }
    
    @Override
    public void sendEquipmentChange(final LivingEntity entity, final Map<EquipmentSlot, ItemStack> items) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        Preconditions.checkArgument(items != null, (Object)"items cannot be null");
        Preconditions.checkArgument(!items.isEmpty(), (Object)"items cannot be empty");
        if (this.getHandle().connection == null) {
            return;
        }
        final List<Pair<net.minecraft.world.entity.EquipmentSlot, net.minecraft.world.item.ItemStack>> equipment = new ArrayList<Pair<net.minecraft.world.entity.EquipmentSlot, net.minecraft.world.item.ItemStack>>(items.size());
        for (final Map.Entry<EquipmentSlot, ItemStack> entry : items.entrySet()) {
            final EquipmentSlot slot = entry.getKey();
            Preconditions.checkArgument(slot != null, (Object)"Cannot set null EquipmentSlot");
            equipment.add(new Pair<net.minecraft.world.entity.EquipmentSlot, net.minecraft.world.item.ItemStack>(CraftEquipmentSlot.getNMS(slot), CraftItemStack.asNMSCopy(entry.getValue())));
        }
        this.getHandle().connection.send(new ClientboundSetEquipmentPacket(entity.getEntityId(), equipment));
    }
    
    @Override
    public void sendPotionEffectChange(final LivingEntity entity, final PotionEffect effect) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        Preconditions.checkArgument(effect != null, (Object)"Effect cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundUpdateMobEffectPacket(entity.getEntityId(), CraftPotionUtil.fromBukkit(effect), true));
    }
    
    @Override
    public void sendPotionEffectChangeRemove(final LivingEntity entity, final PotionEffectType type) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        Preconditions.checkArgument(type != null, (Object)"Type cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundRemoveMobEffectPacket(entity.getEntityId(), CraftPotionEffectType.bukkitToMinecraftHolder(type)));
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        return this.clientWorldBorder;
    }
    
    @Override
    public void setWorldBorder(final WorldBorder border) {
        final CraftWorldBorder craftBorder = (CraftWorldBorder)border;
        if (border != null && !craftBorder.isVirtual() && !craftBorder.getWorld().equals(this.getWorld())) {
            throw new UnsupportedOperationException("Cannot set player world border to that of another world");
        }
        if (this.clientWorldBorder != null) {
            this.clientWorldBorder.getHandle().removeListener(this.clientWorldBorderListener);
        }
        net.minecraft.world.level.border.WorldBorder newWorldBorder;
        if (craftBorder == null || !craftBorder.isVirtual()) {
            this.clientWorldBorder = null;
            newWorldBorder = ((CraftWorldBorder)this.getWorld().getWorldBorder()).getHandle();
        }
        else {
            this.clientWorldBorder = craftBorder;
            this.clientWorldBorder.getHandle().addListener(this.clientWorldBorderListener);
            newWorldBorder = this.clientWorldBorder.getHandle();
        }
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        connection.send(new ClientboundSetBorderSizePacket(newWorldBorder));
        connection.send(new ClientboundSetBorderLerpSizePacket(newWorldBorder));
        connection.send(new ClientboundSetBorderCenterPacket(newWorldBorder));
        connection.send(new ClientboundSetBorderWarningDelayPacket(newWorldBorder));
        connection.send(new ClientboundSetBorderWarningDistancePacket(newWorldBorder));
    }
    
    private BorderChangeListener createWorldBorderListener() {
        return new BorderChangeListener() {
            @Override
            public void onSetSize(final net.minecraft.world.level.border.WorldBorder border, final double size) {
                CraftPlayer.this.getHandle().connection.send(new ClientboundSetBorderSizePacket(border));
            }
            
            @Override
            public void onLerpSize(final net.minecraft.world.level.border.WorldBorder border, final double fromSize, final double toSize, final long time, final long gameTime) {
                CraftPlayer.this.getHandle().connection.send(new ClientboundSetBorderLerpSizePacket(border));
            }
            
            @Override
            public void onSetCenter(final net.minecraft.world.level.border.WorldBorder border, final double centerX, final double centerZ) {
                CraftPlayer.this.getHandle().connection.send(new ClientboundSetBorderCenterPacket(border));
            }
            
            @Override
            public void onSetWarningTime(final net.minecraft.world.level.border.WorldBorder border, final int warningTime) {
                CraftPlayer.this.getHandle().connection.send(new ClientboundSetBorderWarningDelayPacket(border));
            }
            
            @Override
            public void onSetWarningBlocks(final net.minecraft.world.level.border.WorldBorder border, final int warningBlockDistance) {
                CraftPlayer.this.getHandle().connection.send(new ClientboundSetBorderWarningDistancePacket(border));
            }
            
            @Override
            public void onSetDamagePerBlock(final net.minecraft.world.level.border.WorldBorder border, final double damagePerBlock) {
            }
            
            @Override
            public void onSetSafeZone(final net.minecraft.world.level.border.WorldBorder border, final double safeZoneRadius) {
            }
        };
    }
    
    public boolean hasClientWorldBorder() {
        return this.clientWorldBorder != null;
    }
    
    @Override
    public void sendMap(final MapView map) {
        if (this.getHandle().connection == null) {
            return;
        }
        final RenderData data = ((CraftMapView)map).render(this);
        final Collection<MapDecoration> icons = new ArrayList<MapDecoration>();
        for (final MapCursor cursor : data.cursors) {
            if (cursor.isVisible()) {
                icons.add(new MapDecoration(CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), CraftChatMessage.fromStringOrOptional(cursor.getCaption())));
            }
        }
        final ClientboundMapItemDataPacket packet = new ClientboundMapItemDataPacket(new MapId(map.getId()), map.getScale().getValue(), map.isLocked(), icons, new MapItemSavedData.MapPatch(0, 0, 128, 128, data.buffer));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void sendHurtAnimation(final float yaw) {
        this.sendHurtAnimation(yaw, this);
    }
    
    public void sendHurtAnimation(final float yaw, final Entity target) {
        if (this.getHandle().connection == null) {
            return;
        }
        final float actualYaw = yaw + 90.0f;
        this.getHandle().connection.send(new ClientboundHurtAnimationPacket(target.getEntityId(), actualYaw));
    }
    
    @Override
    public void sendLinks(final ServerLinks links) {
        if (this.getHandle().connection == null) {
            return;
        }
        Preconditions.checkArgument(links != null, (Object)"links cannot be null");
        final net.minecraft.server.ServerLinks nms = ((CraftServerLinks)links).getServerLinks();
        this.getHandle().connection.send(new ClientboundServerLinksPacket(nms.untrust()));
    }
    
    @Override
    public void addCustomChatCompletions(final Collection<String> completions) {
        this.sendCustomChatCompletionPacket(completions, ClientboundCustomChatCompletionsPacket.Action.ADD);
    }
    
    @Override
    public void removeCustomChatCompletions(final Collection<String> completions) {
        this.sendCustomChatCompletionPacket(completions, ClientboundCustomChatCompletionsPacket.Action.REMOVE);
    }
    
    @Override
    public void setCustomChatCompletions(final Collection<String> completions) {
        new PlayerSendCustomChatCompletionsEvent(this, completions).callEvent();
        this.sendCustomChatCompletionPacket(completions, ClientboundCustomChatCompletionsPacket.Action.SET);
    }
    
    private void sendCustomChatCompletionPacket(final Collection<String> completions, final ClientboundCustomChatCompletionsPacket.Action action) {
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundCustomChatCompletionsPacket packet = new ClientboundCustomChatCompletionsPacket(action, new ArrayList<String>(completions));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void showWinScreen() {
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundGameEventPacket packet = new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 1.0f);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public boolean hasSeenWinScreen() {
        return this.getHandle().seenCredits;
    }
    
    @Override
    public void setHasSeenWinScreen(final boolean hasSeenWinScreen) {
        this.getHandle().seenCredits = hasSeenWinScreen;
    }
    
    @Override
    public void setRotation(final float yaw, final float pitch) {
        if (this.getHandle().connection == null) {
            return;
        }
        super.setRotation(yaw, pitch);
    }
    
    @Override
    public void lookAt(final Entity entity, final LookAnchor playerAnchor, final LookAnchor entityAnchor) {
        this.getHandle().lookAt(CraftEntity.toNmsAnchor(playerAnchor), ((CraftEntity)entity).getHandle(), CraftEntity.toNmsAnchor(entityAnchor));
    }
    
    @Override
    protected boolean teleport0(final Location location, final PlayerTeleportEvent.TeleportCause cause, final TeleportFlag... flags) {
        return this.getHandle().connection != null && (location.getWorld() == this.getWorld() || this.getHandle().passengers.isEmpty()) && super.teleport0(location, cause, flags);
    }
    
    @Override
    public void setSneaking(final boolean sneak) {
        this.getHandle().setShiftKeyDown(sneak);
    }
    
    @Override
    public boolean isSneaking() {
        return this.getHandle().isShiftKeyDown();
    }
    
    @Override
    public boolean isSprinting() {
        return this.getHandle().isSprinting();
    }
    
    @Override
    public void setSprinting(final boolean sprinting) {
        this.getHandle().setSprinting(sprinting);
    }
    
    @Override
    public void loadData() {
        final Optional<Object> map = super.server.getHandle().playerIo.load(this.getHandle().nameAndId()).map(tag -> TagValueInput.create(ProblemReporter.DISCARDING, super.server.getServer().registryAccess(), tag));
        final ServerPlayer handle = this.getHandle();
        Objects.requireNonNull(handle);
        map.ifPresent((Consumer<? super Object>)handle::load);
    }
    
    @Override
    public void saveData() {
        super.server.getHandle().playerIo.save(this.getHandle());
    }
    
    @Deprecated
    @Override
    public void updateInventory() {
        this.getHandle().containerMenu.sendAllDataToRemote();
    }
    
    @Override
    public void setSleepingIgnored(final boolean isSleeping) {
        this.getHandle().fauxSleeping = isSleeping;
        ((CraftWorld)this.getWorld()).getHandle().updateSleepingPlayerList();
    }
    
    @Override
    public boolean isSleepingIgnored() {
        return this.getHandle().fauxSleeping;
    }
    
    @Override
    public Location getRespawnLocation(final boolean loadLocationAndValidate) {
        final ServerPlayer.RespawnConfig respawnConfig = this.getHandle().getRespawnConfig();
        if (respawnConfig == null) {
            return null;
        }
        final LevelData.RespawnData respawnData = respawnConfig.respawnData();
        final ServerLevel world = super.server.getServer().getLevel(respawnData.dimension());
        if (world == null) {
            return null;
        }
        if (!loadLocationAndValidate) {
            return CraftLocation.toBukkit(respawnData.pos(), world, respawnData.yaw(), respawnData.pitch());
        }
        return ServerPlayer.findRespawnAndUseSpawnBlock(world, respawnConfig, false).map(pos -> CraftLocation.toBukkit(pos.position(), world, pos.yaw(), pos.pitch())).orElse(null);
    }
    
    @Override
    public void setRespawnLocation(final Location location, final boolean override) {
        if (location == null) {
            this.getHandle().setRespawnPosition(null, false, PlayerSetSpawnEvent.Cause.PLUGIN);
        }
        else {
            this.getHandle().setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(((CraftWorld)location.getWorld()).getHandle().dimension(), CraftLocation.toBlockPosition(location), location.getYaw(), location.getPitch()), override), false, PlayerSetSpawnEvent.Cause.PLUGIN);
        }
    }
    
    @Override
    public Collection<EnderPearl> getEnderPearls() {
        return this.getHandle().getEnderPearls().stream().map(e -> (EnderPearl)e.getBukkitEntity()).collect((Collector<? super Object, ?, Collection<EnderPearl>>)Collectors.toList());
    }
    
    @Override
    public Input getCurrentInput() {
        return new CraftInput(this.getHandle().getLastClientInput());
    }
    
    @Override
    public Location getBedLocation() {
        Preconditions.checkState(this.isSleeping(), (Object)"Not sleeping");
        final BlockPos bed = this.getHandle().getRespawnConfig().respawnData().pos();
        return CraftLocation.toBukkit(bed, this.getWorld());
    }
    
    @Override
    public boolean hasDiscoveredRecipe(final NamespacedKey recipe) {
        Preconditions.checkArgument(recipe != null, (Object)"recipe cannot be null");
        return this.getHandle().getRecipeBook().contains(CraftRecipe.toMinecraft(recipe));
    }
    
    @Override
    public Set<NamespacedKey> getDiscoveredRecipes() {
        final ImmutableSet.Builder<NamespacedKey> bukkitRecipeKeys = ImmutableSet.builder();
        this.getHandle().getRecipeBook().known.forEach(key -> bukkitRecipeKeys.add(CraftNamespacedKey.fromMinecraft(key.identifier())));
        return bukkitRecipeKeys.build();
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, this.getHandle());
    }
    
    @Override
    public int getStatistic(final Statistic statistic) {
        return CraftStatistic.getStatistic(this.getHandle().getStats(), statistic);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final int amount) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, amount, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final int amount) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, amount, this.getHandle());
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final int newValue) {
        CraftStatistic.setStatistic(this.getHandle().getStats(), statistic, newValue, this.getHandle());
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final Material material) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, material, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final Material material) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, material, this.getHandle());
    }
    
    @Override
    public int getStatistic(final Statistic statistic, final Material material) {
        return CraftStatistic.getStatistic(this.getHandle().getStats(), statistic, material);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final Material material, final int amount) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, material, amount, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final Material material, final int amount) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, material, amount, this.getHandle());
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final Material material, final int newValue) {
        CraftStatistic.setStatistic(this.getHandle().getStats(), statistic, material, newValue, this.getHandle());
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, entityType, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, entityType, this.getHandle());
    }
    
    @Override
    public int getStatistic(final Statistic statistic, final EntityType entityType) {
        return CraftStatistic.getStatistic(this.getHandle().getStats(), statistic, entityType);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType, final int amount) {
        CraftStatistic.incrementStatistic(this.getHandle().getStats(), statistic, entityType, amount, this.getHandle());
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType, final int amount) {
        CraftStatistic.decrementStatistic(this.getHandle().getStats(), statistic, entityType, amount, this.getHandle());
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final EntityType entityType, final int newValue) {
        CraftStatistic.setStatistic(this.getHandle().getStats(), statistic, entityType, newValue, this.getHandle());
    }
    
    @Override
    public void setPlayerTime(final long time, final boolean relative) {
        this.getHandle().timeOffset = time;
        this.getHandle().relativeTime = relative;
        if (this.getHandle().connection == null) {
            return;
        }
        final long gameTime = this.getHandle().level().getGameTime();
        final long dayTime = this.getHandle().getPlayerTime();
        final boolean tickDayTime = this.getHandle().relativeTime && this.getHandle().level().getGameRules().get(GameRules.ADVANCE_TIME);
        this.getHandle().connection.send(new ClientboundSetTimePacket(gameTime, dayTime, tickDayTime));
    }
    
    @Override
    public long getPlayerTimeOffset() {
        return this.getHandle().timeOffset;
    }
    
    @Override
    public long getPlayerTime() {
        return this.getHandle().getPlayerTime();
    }
    
    @Override
    public boolean isPlayerTimeRelative() {
        return this.getHandle().relativeTime;
    }
    
    @Override
    public void resetPlayerTime() {
        this.setPlayerTime(0L, true);
    }
    
    @Override
    public void setPlayerWeather(final WeatherType type) {
        this.getHandle().setPlayerWeather(type, true);
    }
    
    @Override
    public WeatherType getPlayerWeather() {
        return this.getHandle().weatherType;
    }
    
    @Override
    public int getExpCooldown() {
        return this.getHandle().takeXpDelay;
    }
    
    @Override
    public void setExpCooldown(final int ticks) {
        this.getHandle().takeXpDelay = CraftEventFactory.callPlayerXpCooldownEvent(this.getHandle(), ticks, PlayerExpCooldownChangeEvent.ChangeReason.PLUGIN).getNewCooldown();
    }
    
    @Override
    public void resetPlayerWeather() {
        this.getHandle().resetPlayerWeather();
    }
    
    @Override
    public boolean isBanned() {
        return super.server.getBanList(BanList.Type.PROFILE).isBanned(this.getPlayerProfile());
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Date expires, final String source) {
        return this.ban(reason, expires, source, true);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Instant expires, final String source) {
        return this.ban(reason, (expires != null) ? Date.from(expires) : null, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Duration duration, final String source) {
        return this.ban(reason, (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Date expires, final String source, final boolean kickPlayer) {
        final BanEntry<PlayerProfile> banEntry = super.server.getBanList(BanList.Type.PROFILE).addBan(this.getPlayerProfile(), reason, expires, source);
        if (kickPlayer) {
            this.kickPlayer(reason);
        }
        return banEntry;
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Instant instant, final String source, final boolean kickPlayer) {
        return this.ban(reason, (instant != null) ? Date.from(instant) : null, source, kickPlayer);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Duration duration, final String source, final boolean kickPlayer) {
        return this.ban(reason, (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null, source, kickPlayer);
    }
    
    @Override
    public BanEntry<InetAddress> banIp(final String reason, final Date expires, final String source, final boolean kickPlayer) {
        Preconditions.checkArgument(this.getAddress() != null, (Object)"The Address of this Player is null");
        final BanEntry<InetAddress> banEntry = super.server.getBanList(BanList.Type.IP).addBan(this.getAddress().getAddress(), reason, expires, source);
        if (kickPlayer) {
            this.kickPlayer(reason);
        }
        return banEntry;
    }
    
    @Override
    public BanEntry<InetAddress> banIp(final String reason, final Instant instant, final String source, final boolean kickPlayer) {
        return this.banIp(reason, (instant != null) ? Date.from(instant) : null, source, kickPlayer);
    }
    
    @Override
    public BanEntry<InetAddress> banIp(final String reason, final Duration duration, final String source, final boolean kickPlayer) {
        return this.banIp(reason, (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null, source, kickPlayer);
    }
    
    @Override
    public boolean isWhitelisted() {
        return super.server.getHandle().getWhiteList().isWhiteListed(this.getHandle().nameAndId());
    }
    
    @Override
    public void setWhitelisted(final boolean value) {
        if (value) {
            super.server.getHandle().getWhiteList().add(new UserWhiteListEntry(this.getHandle().nameAndId()));
        }
        else {
            super.server.getHandle().getWhiteList().remove(this.getHandle().nameAndId());
        }
    }
    
    @Override
    public void setGameMode(final GameMode mode) {
        Preconditions.checkArgument(mode != null, (Object)"GameMode cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().setGameMode(GameType.byId(mode.getValue()), PlayerGameModeChangeEvent.Cause.PLUGIN, null);
    }
    
    @Override
    public GameMode getGameMode() {
        return GameMode.getByValue(this.getHandle().gameMode.getGameModeForPlayer().getId());
    }
    
    @Override
    public GameMode getPreviousGameMode() {
        final GameType previousGameMode = this.getHandle().gameMode.getPreviousGameModeForPlayer();
        return (previousGameMode == null) ? null : GameMode.getByValue(previousGameMode.getId());
    }
    
    @Override
    public int applyMending(int amount) {
        final ServerPlayer handle = this.getHandle();
        final Optional<EnchantedItemInUse> stackEntry = EnchantmentHelper.getRandomItemWith(EnchantmentEffectComponents.REPAIR_WITH_XP, handle, net.minecraft.world.item.ItemStack::isDamaged);
        final net.minecraft.world.item.ItemStack itemstack = stackEntry.map((Function<? super EnchantedItemInUse, ? extends net.minecraft.world.item.ItemStack>)EnchantedItemInUse::itemStack).orElse(net.minecraft.world.item.ItemStack.EMPTY);
        if (!itemstack.isEmpty() && itemstack.getItem().components().has(DataComponents.MAX_DAMAGE)) {
            final ExperienceOrb orb = net.minecraft.world.entity.EntityType.EXPERIENCE_ORB.create(handle.level(), EntitySpawnReason.COMMAND);
            orb.setValue(amount);
            orb.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.CUSTOM;
            orb.setPosRaw(handle.getX(), handle.getY(), handle.getZ());
            final int possibleDurabilityFromXp = EnchantmentHelper.modifyDurabilityToRepairFromXp(handle.level(), itemstack, amount);
            int i = Math.min(possibleDurabilityFromXp, itemstack.getDamageValue());
            final int consumedExperience = (i > 0) ? (i * amount / possibleDurabilityFromXp) : possibleDurabilityFromXp;
            final PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(handle, orb, itemstack, stackEntry.get().inSlot(), i, consumedExperience);
            i = event.getRepairAmount();
            orb.discard(EntityRemoveEvent.Cause.DESPAWN);
            if (!event.isCancelled()) {
                amount -= consumedExperience;
                itemstack.setDamageValue(itemstack.getDamageValue() - i);
            }
        }
        return amount;
    }
    
    @Override
    public void giveExp(int exp, final boolean applyMending) {
        if (applyMending) {
            exp = this.applyMending(exp);
        }
        this.getHandle().giveExperiencePoints(exp);
    }
    
    @Override
    public void giveExpLevels(final int levels) {
        this.getHandle().giveExperienceLevels(levels);
    }
    
    @Override
    public float getExp() {
        return this.getHandle().experienceProgress;
    }
    
    @Override
    public void setExp(final float exp) {
        Preconditions.checkArgument(exp >= 0.0 && exp <= 1.0, "Experience progress must be between 0.0 and 1.0 (%s)", (Object)exp);
        this.getHandle().experienceProgress = exp;
        this.getHandle().lastSentExp = -1;
    }
    
    @Override
    public int getLevel() {
        return this.getHandle().experienceLevel;
    }
    
    @Override
    public void setLevel(final int level) {
        Preconditions.checkArgument(level >= 0, "Experience level must not be negative (%s)", level);
        this.getHandle().experienceLevel = level;
        this.getHandle().lastSentExp = -1;
    }
    
    @Override
    public int getTotalExperience() {
        return this.getHandle().totalExperience;
    }
    
    @Override
    public void setTotalExperience(final int exp) {
        Preconditions.checkArgument(exp >= 0, "Total experience points must not be negative (%s)", exp);
        this.getHandle().totalExperience = exp;
    }
    
    @Override
    public int calculateTotalExperiencePoints() {
        return this.calculateTotalExperiencePoints(this.getLevel()) + Math.round(this.getExperiencePointsNeededForNextLevel() * this.getExp());
    }
    
    @Override
    public void setExperienceLevelAndProgress(final int totalExperience) {
        Preconditions.checkArgument(totalExperience >= 0, "Total experience points must not be negative (%s)", totalExperience);
        final int level = this.calculateLevelsForExperiencePoints(totalExperience);
        final int remainingPoints = totalExperience - this.calculateTotalExperiencePoints(level);
        this.getHandle().experienceLevel = level;
        this.getHandle().experienceProgress = remainingPoints / (float)this.getExperiencePointsNeededForNextLevel();
        this.getHandle().lastSentExp = -1;
    }
    
    @Override
    public int getExperiencePointsNeededForNextLevel() {
        return this.getHandle().getXpNeededForNextLevel();
    }
    
    private int calculateTotalExperiencePoints(final int level) {
        if (level <= 16) {
            return (int)(Math.pow(level, 2.0) + 6 * level);
        }
        if (level <= 31) {
            return (int)(2.5 * Math.pow(level, 2.0) - 40.5 * level + 360.0);
        }
        return (int)(4.5 * Math.pow(level, 2.0) - 162.5 * level + 2220.0);
    }
    
    private int calculateLevelsForExperiencePoints(final int points) {
        if (points <= 352) {
            return (int)Math.floor(Math.sqrt(points + 9) - 3.0);
        }
        if (points <= 1507) {
            return (int)Math.floor(8.1 + Math.sqrt(0.4 * (points - 195.975)));
        }
        return (int)Math.floor(18.055555555555557 + Math.sqrt(0.2222222222222222 * (points - 752.9861111111111)));
    }
    
    @Override
    public void sendExperienceChange(final float progress) {
        this.sendExperienceChange(progress, this.getLevel());
    }
    
    @Override
    public void sendExperienceChange(final float progress, final int level) {
        Preconditions.checkArgument(progress >= 0.0 && progress <= 1.0, "Experience progress must be between 0.0 and 1.0 (%s)", (Object)progress);
        Preconditions.checkArgument(level >= 0, "Experience level must not be negative (%s)", level);
        if (this.getHandle().connection == null) {
            return;
        }
        final ClientboundSetExperiencePacket packet = new ClientboundSetExperiencePacket(progress, this.getTotalExperience(), level);
        this.getHandle().connection.send(packet);
    }
    
    private static WeakReference<Plugin> getPluginWeakReference(final Plugin plugin) {
        return (plugin == null) ? null : CraftPlayer.pluginWeakReferences.computeIfAbsent(plugin, WeakReference::new);
    }
    
    @Deprecated
    @Override
    public void hidePlayer(final Player player) {
        this.hideEntity0(null, player);
    }
    
    @Override
    public void hideEntity(final Plugin plugin, final Entity entity) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        Preconditions.checkArgument(plugin.isEnabled(), "Plugin (%s) cannot be disabled", plugin.getName());
        this.hideEntity0(plugin, entity);
    }
    
    private void hideEntity0(final Plugin plugin, final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity hidden cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        if (this.equals(entity)) {
            return;
        }
        boolean shouldHide;
        if (entity.isVisibleByDefault()) {
            shouldHide = this.addInvertedVisibility(plugin, entity);
        }
        else {
            shouldHide = this.removeInvertedVisibility(plugin, entity);
        }
        if (shouldHide) {
            this.untrackAndHideEntity(entity);
        }
    }
    
    private boolean addInvertedVisibility(final Plugin plugin, final Entity entity) {
        Set<WeakReference<Plugin>> invertedPlugins = this.invertedVisibilityEntities.get(entity.getUniqueId());
        if (invertedPlugins != null) {
            invertedPlugins.add(getPluginWeakReference(plugin));
            return false;
        }
        invertedPlugins = new HashSet<WeakReference<Plugin>>();
        invertedPlugins.add(getPluginWeakReference(plugin));
        this.invertedVisibilityEntities.put(entity.getUniqueId(), invertedPlugins);
        return true;
    }
    
    private void untrackAndHideEntity(final Entity entity) {
        final net.minecraft.world.entity.Entity other = ((CraftEntity)entity).getHandle();
        this.unregisterEntity(other);
        super.server.getPluginManager().callEvent(new PlayerHideEntityEvent(this, entity));
    }
    
    private void unregisterEntity(final net.minecraft.world.entity.Entity other) {
        final ChunkMap tracker = this.getHandle().level().getChunkSource().chunkMap;
        final ChunkMap.TrackedEntity entry = tracker.entityMap.get(other.getId());
        if (entry != null) {
            entry.removePlayer(this.getHandle());
        }
        if (other instanceof final ServerPlayer otherPlayer) {
            if (this.getHandle().sentListPacket && otherPlayer.sentListPacket) {
                this.getHandle().connection.send(new ClientboundPlayerInfoRemovePacket(List.of(otherPlayer.getUUID())));
            }
        }
    }
    
    void resetAndHideEntity(final Entity entity) {
        if (this.equals(entity)) {
            return;
        }
        if (this.invertedVisibilityEntities.remove(entity.getUniqueId()) == null) {
            this.untrackAndHideEntity(entity);
        }
    }
    
    @Deprecated
    @Override
    public void showPlayer(final Player player) {
        this.showEntity0(null, player);
    }
    
    @Override
    public void showEntity(final Plugin plugin, final Entity entity) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        this.showEntity0(plugin, entity);
    }
    
    private void showEntity0(final Plugin plugin, final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity show cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        if (this.equals(entity)) {
            return;
        }
        boolean shouldShow;
        if (entity.isVisibleByDefault()) {
            shouldShow = this.removeInvertedVisibility(plugin, entity);
        }
        else {
            shouldShow = this.addInvertedVisibility(plugin, entity);
        }
        if (shouldShow) {
            this.trackAndShowEntity(entity);
        }
    }
    
    private boolean removeInvertedVisibility(final Plugin plugin, final Entity entity) {
        final Set<WeakReference<Plugin>> invertedPlugins = this.invertedVisibilityEntities.get(entity.getUniqueId());
        if (invertedPlugins == null) {
            return false;
        }
        invertedPlugins.remove(getPluginWeakReference(plugin));
        if (!invertedPlugins.isEmpty()) {
            return false;
        }
        this.invertedVisibilityEntities.remove(entity.getUniqueId());
        return true;
    }
    
    private void trackAndShowEntity(final Entity entity) {
        this.trackAndShowEntity(entity, null);
    }
    
    private void trackAndShowEntity(final Entity entity, final UUID uuidOverride) {
        final ChunkMap tracker = this.getHandle().level().getChunkSource().chunkMap;
        final net.minecraft.world.entity.Entity other = ((CraftEntity)entity).getHandle();
        if (other instanceof final ServerPlayer otherPlayer) {
            UUID original = null;
            if (uuidOverride != null) {
                original = otherPlayer.getUUID();
                otherPlayer.setUUID(uuidOverride);
            }
            this.getHandle().connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(otherPlayer), this.getHandle()));
            if (original != null) {
                otherPlayer.setUUID(original);
            }
        }
        final ChunkMap.TrackedEntity entry = tracker.entityMap.get(other.getId());
        if (entry != null && !entry.seenBy.contains(this.getHandle().connection)) {
            entry.updatePlayer(this.getHandle());
        }
        super.server.getPluginManager().callEvent(new PlayerShowEntityEvent(this, entity));
    }
    
    @Override
    public void setPlayerProfile(final PlayerProfile profile) {
        final ServerPlayer self = this.getHandle();
        final GameProfile gameProfile = CraftPlayerProfile.asAuthlibCopy(profile);
        if (!self.sentListPacket) {
            self.gameProfile = gameProfile;
            return;
        }
        final List<ServerPlayer> players = super.server.getServer().getPlayerList().players;
        for (final ServerPlayer player : players) {
            final CraftPlayer bukkitPlayer = player.getBukkitEntity();
            if (bukkitPlayer.canSee(this)) {
                bukkitPlayer.unregisterEntity(self);
            }
        }
        self.gameProfile = gameProfile;
        for (final ServerPlayer player : players) {
            final CraftPlayer bukkitPlayer = player.getBukkitEntity();
            if (bukkitPlayer.canSee(this)) {
                bukkitPlayer.trackAndShowEntity(self.getBukkitEntity(), gameProfile.id());
            }
        }
        this.refreshPlayer();
    }
    
    void resetAndShowEntity(final Entity entity) {
        if (this.equals(entity)) {
            return;
        }
        if (this.invertedVisibilityEntities.remove(entity.getUniqueId()) == null) {
            this.trackAndShowEntity(entity);
        }
    }
    
    @Override
    public PlayerProfile getPlayerProfile() {
        return new CraftPlayerProfile(this);
    }
    
    private void refreshPlayer() {
        final ServerPlayer handle = this.getHandle();
        final ServerGamePacketListenerImpl connection = handle.connection;
        final ServerLevel level = handle.level();
        connection.send(new ClientboundRespawnPacket(handle.createCommonSpawnInfo(level), (byte)3));
        handle.onUpdateAbilities();
        connection.internalTeleport(PositionMoveRotation.of(this.getHandle()), Collections.emptySet());
        final PlayerList playerList = super.server.getServer().getPlayerList();
        playerList.sendPlayerPermissionLevel(handle, false);
        playerList.sendLevelInfo(handle, level);
        playerList.sendAllPlayerInfo(handle);
        connection.send(new ClientboundSetExperiencePacket(handle.experienceProgress, handle.totalExperience, handle.experienceLevel));
        for (final MobEffectInstance mobEffect : handle.getActiveEffects()) {
            connection.send(new ClientboundUpdateMobEffectPacket(handle.getId(), mobEffect, false));
        }
    }
    
    public void onEntityRemove(final net.minecraft.world.entity.Entity entity) {
        this.invertedVisibilityEntities.remove(entity.getUUID());
    }
    
    @Override
    public boolean canSee(final Player player) {
        return this.canSee((Entity)player);
    }
    
    @Override
    public boolean canSee(final Entity entity) {
        return UniverseConfig.disableBukkitVanishAPI || this.equals(entity) || (entity.isVisibleByDefault() ^ (!this.invertedVisibilityEntities.isEmpty() && this.invertedVisibilityEntities.containsKey(entity.getUniqueId())));
    }
    
    public boolean canSeeTrackerPlayer(final Entity entity) {
        return UniverseConfig.disableBukkitVanishAPI || (entity.isVisibleByDefault() ^ (!this.invertedVisibilityEntities.isEmpty() && this.invertedVisibilityEntities.containsKey(entity.getUniqueId())));
    }
    
    public boolean canSeePlayer(final UUID uuid) {
        final Entity entity = this.getServer().getPlayer(uuid);
        return entity != null && this.canSee(entity);
    }
    
    @Override
    public boolean isListed(final Player other) {
        return !this.unlistedEntities.contains(other.getUniqueId());
    }
    
    @Override
    public boolean unlistPlayer(final Player other) {
        Preconditions.checkNotNull(other, (Object)"hidden entity cannot be null");
        if (this.getHandle().connection == null) {
            return false;
        }
        if (!this.canSee(other)) {
            return false;
        }
        if (this.unlistedEntities.add(other.getUniqueId())) {
            this.getHandle().connection.send(ClientboundPlayerInfoUpdatePacket.updateListed(other.getUniqueId(), false));
            return true;
        }
        return false;
    }
    
    @Override
    public boolean listPlayer(final Player other) {
        Preconditions.checkNotNull(other, (Object)"hidden entity cannot be null");
        if (this.getHandle().connection == null) {
            return false;
        }
        if (!this.canSee(other)) {
            throw new IllegalStateException("Player cannot see other player");
        }
        if (this.unlistedEntities.remove(other.getUniqueId())) {
            this.getHandle().connection.send(ClientboundPlayerInfoUpdatePacket.updateListed(other.getUniqueId(), true));
            return true;
        }
        return false;
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("name", this.getName());
        return result;
    }
    
    @Override
    public Player getPlayer() {
        return this;
    }
    
    @Override
    public long getFirstPlayed() {
        return this.firstPlayed;
    }
    
    @Override
    public long getLastPlayed() {
        return this.lastPlayed;
    }
    
    @Override
    public boolean hasPlayedBefore() {
        return this.hasPlayedBefore;
    }
    
    public void setFirstPlayed(final long firstPlayed) {
        this.firstPlayed = firstPlayed;
    }
    
    @Override
    public long getLastLogin() {
        return this.getHandle().loginTime;
    }
    
    @Override
    public long getLastSeen() {
        return this.isOnline() ? System.currentTimeMillis() : this.lastSaveTime;
    }
    
    public void readExtraData(final ValueInput input) {
        this.hasPlayedBefore = true;
        input.child("bukkit").ifPresent(data -> {
            this.firstPlayed = data.getLongOr("firstPlayed", 0L);
            this.lastPlayed = data.getLongOr("lastPlayed", 0L);
            final ServerPlayer handle = this.getHandle();
            handle.newExp = data.getIntOr("newExp", 0);
            handle.newTotalExp = data.getIntOr("newTotalExp", 0);
            handle.newLevel = data.getIntOr("newLevel", 0);
            handle.expToDrop = data.getIntOr("expToDrop", 0);
            handle.keepLevel = data.getBooleanOr("keepLevel", false);
        });
    }
    
    public void setExtraData(final ValueOutput output) {
        this.lastSaveTime = System.currentTimeMillis();
        final ValueOutput data = output.child("bukkit");
        final ServerPlayer handle = this.getHandle();
        data.putInt("newExp", handle.newExp);
        data.putInt("newTotalExp", handle.newTotalExp);
        data.putInt("newLevel", handle.newLevel);
        data.putInt("expToDrop", handle.expToDrop);
        data.putBoolean("keepLevel", handle.keepLevel);
        data.putLong("firstPlayed", this.getFirstPlayed());
        data.putLong("lastPlayed", System.currentTimeMillis());
        data.putString("lastKnownName", handle.getGameProfile().name());
        final ValueOutput paper = output.child("Paper");
        paper.putLong("LastLogin", handle.loginTime);
        paper.putLong("LastSeen", System.currentTimeMillis());
    }
    
    @Override
    public boolean beginConversation(final Conversation conversation) {
        return this.conversationTracker.beginConversation(conversation);
    }
    
    @Override
    public void abandonConversation(final Conversation conversation) {
        this.conversationTracker.abandonConversation(conversation, new ConversationAbandonedEvent(conversation, new ManuallyAbandonedConversationCanceller()));
    }
    
    @Override
    public void abandonConversation(final Conversation conversation, final ConversationAbandonedEvent details) {
        this.conversationTracker.abandonConversation(conversation, details);
    }
    
    @Override
    public void acceptConversationInput(final String input) {
        this.conversationTracker.acceptConversationInput(input);
    }
    
    @Override
    public boolean isConversing() {
        return this.conversationTracker.isConversing();
    }
    
    @Override
    public void sendPluginMessage(final Plugin source, final String channel, final byte[] message) {
        StandardMessenger.validatePluginMessage(super.server.getMessenger(), source, channel, message);
        if (this.getHandle().connection == null) {
            return;
        }
        if (this.channels().contains(channel)) {
            final Identifier id = Identifier.parse(StandardMessenger.validateAndCorrectChannel(channel));
            this.sendCustomPayload(id, message);
        }
    }
    
    private void sendCustomPayload(final Identifier id, final byte[] message) {
        final ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(new DiscardedPayload(id, message));
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public void setResourcePack(final String url, final byte[] hash, final String prompt, final boolean force) {
        Preconditions.checkArgument(url != null, (Object)"Resource pack URL cannot be null");
        this.setResourcePack(UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)), url, hash, prompt, force);
    }
    
    @Override
    public void setResourcePack(final UUID id, final String url, final byte[] hash, final String prompt, final boolean force) {
        Preconditions.checkArgument(id != null, (Object)"Resource pack ID cannot be null");
        Preconditions.checkArgument(url != null, (Object)"Resource pack URL cannot be null");
        String hashStr = "";
        if (hash != null) {
            Preconditions.checkArgument(hash.length == 20, "Resource pack hash should be 20 bytes long but was %s", hash.length);
            hashStr = BaseEncoding.base16().lowerCase().encode(hash);
        }
        this.handlePushResourcePack(new ClientboundResourcePackPushPacket(id, url, hashStr, force, CraftChatMessage.fromStringOrOptional(prompt, true)), true);
    }
    
    @Override
    public void addResourcePack(final UUID id, final String url, final byte[] hash, final String prompt, final boolean force) {
        Preconditions.checkArgument(url != null, (Object)"Resource pack URL cannot be null");
        String hashStr = "";
        if (hash != null) {
            Preconditions.checkArgument(hash.length == 20, "Resource pack hash should be 20 bytes long but was %s", hash.length);
            hashStr = BaseEncoding.base16().lowerCase().encode(hash);
        }
        this.handlePushResourcePack(new ClientboundResourcePackPushPacket(id, url, hashStr, force, CraftChatMessage.fromStringOrOptional(prompt, true)), false);
    }
    
    @Override
    public void setResourcePack(final UUID uuid, final String url, final byte[] hashBytes, final Component prompt, final boolean force) {
        Preconditions.checkArgument(uuid != null, (Object)"Resource pack UUID cannot be null");
        Preconditions.checkArgument(url != null, (Object)"Resource pack URL cannot be null");
        String hash;
        if (hashBytes != null) {
            Preconditions.checkArgument(hashBytes.length == 20, "Resource pack hash should be 20 bytes long but was " + hashBytes.length);
            hash = BaseEncoding.base16().lowerCase().encode(hashBytes);
        }
        else {
            hash = "";
        }
        this.getHandle().connection.send(new ClientboundResourcePackPopPacket(Optional.empty()));
        this.getHandle().connection.send(new ClientboundResourcePackPushPacket(uuid, url, hash, force, Optional.ofNullable(prompt).map((Function<? super Component, ? extends net.minecraft.network.chat.Component>)PaperAdventure::asVanilla)));
    }
    
    void sendBundle(final List<? extends Packet<? extends ClientCommonPacketListener>> packet) {
        this.getHandle().connection.send(new ClientboundBundlePacket((Iterable<Packet<? super ClientGamePacketListener>>)packet));
    }
    
    public void sendResourcePacks(final ResourcePackRequest request) {
        if (this.getHandle().connection == null) {
            return;
        }
        final List<ClientboundResourcePackPushPacket> packs = new ArrayList<ClientboundResourcePackPushPacket>(request.packs().size());
        if (request.replace()) {
            this.clearResourcePacks();
        }
        final net.minecraft.network.chat.Component prompt = PaperAdventure.asVanilla(request.prompt());
        final Iterator<ResourcePackInfo> iter = request.packs().iterator();
        while (iter.hasNext()) {
            final ResourcePackInfo pack = iter.next();
            packs.add(new ClientboundResourcePackPushPacket(pack.id(), pack.uri().toASCIIString(), pack.hash(), request.required(), iter.hasNext() ? Optional.empty() : Optional.ofNullable(prompt)));
            if (request.callback() != ResourcePackCallback.noOp()) {
                this.getHandle().connection.packCallbacks.put(pack.id(), request.callback());
            }
        }
        this.sendBundle(packs);
        super.sendResourcePacks(request);
    }
    
    public void removeResourcePacks(final UUID id, final UUID... others) {
        if (this.getHandle().connection == null) {
            return;
        }
        this.sendBundle(MonkeyBars.nonEmptyArrayToList(pack -> new ClientboundResourcePackPopPacket(Optional.of(pack)), id, others));
    }
    
    public void clearResourcePacks() {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundResourcePackPopPacket(Optional.empty()));
    }
    
    public void showDialog(final DialogLike dialog) {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().openDialog(PaperDialog.bukkitToMinecraftHolder((Dialog)dialog));
    }
    
    public void closeDialog() {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(ClientboundClearDialogPacket.INSTANCE);
    }
    
    @Override
    public PlayerResourcePackStatusEvent.Status getResourcePackStatus() {
        if (this.getHandle().connection == null) {
            throw new UnsupportedOperationException("Too early to call this method at this stage");
        }
        return this.getHandle().connection.connection.resourcePackStatus;
    }
    
    @Override
    public void removeResourcePack(final UUID id) {
        Preconditions.checkArgument(id != null, (Object)"Resource pack id cannot be null");
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundResourcePackPopPacket(Optional.of(id)));
    }
    
    @Override
    public void removeResourcePacks() {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundResourcePackPopPacket(Optional.empty()));
    }
    
    private void handlePushResourcePack(final ClientboundResourcePackPushPacket resourcePackPushPacket, final boolean resetBeforePush) {
        if (this.getHandle().connection == null) {
            return;
        }
        if (resetBeforePush) {
            this.removeResourcePacks();
        }
        this.getHandle().connection.send(resourcePackPushPacket);
    }
    
    @Override
    public Set<String> channels() {
        if (this.getHandle().connection == null) {
            return new HashSet<String>();
        }
        return this.getHandle().connection.pluginMessagerChannels;
    }
    
    @Override
    public Set<String> getListeningPluginChannels() {
        return (Set<String>)ImmutableSet.copyOf((Collection<?>)this.channels());
    }
    
    public void sendSupportedChannels() {
        if (this.getHandle().connection == null) {
            return;
        }
        final Set<String> listening = super.server.getMessenger().getIncomingChannels();
        if (!listening.isEmpty()) {
            final ByteArrayOutputStream stream = new ByteArrayOutputStream();
            for (String channel : listening) {
                try {
                    stream.write(channel.getBytes(StandardCharsets.UTF_8));
                    stream.write(0);
                }
                catch (final IOException ex) {
                    java.util.logging.Logger.getLogger(CraftPlayer.class.getName()).log(java.util.logging.Level.SEVERE, "Could not send Plugin Channel REGISTER to " + this.getName(), (Throwable)ex);
                }
            }
            this.sendCustomPayload(ServerCommonPacketListenerImpl.CUSTOM_REGISTER, stream.toByteArray());
        }
    }
    
    @Override
    public void setMetadata(final String metadataKey, final MetadataValue newMetadataValue) {
        ((MetadataStoreBase<CraftPlayer>)super.server.getPlayerMetadata()).setMetadata(this, metadataKey, newMetadataValue);
    }
    
    @Override
    public List<MetadataValue> getMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftPlayer>)super.server.getPlayerMetadata()).getMetadata(this, metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftPlayer>)super.server.getPlayerMetadata()).hasMetadata(this, metadataKey);
    }
    
    @Override
    public void removeMetadata(final String metadataKey, final Plugin owningPlugin) {
        ((MetadataStoreBase<CraftPlayer>)super.server.getPlayerMetadata()).removeMetadata(this, metadataKey, owningPlugin);
    }
    
    @Override
    public boolean setWindowProperty(final InventoryView.Property prop, final int value) {
        final AbstractContainerMenu container = this.getHandle().containerMenu;
        if (container.getBukkitView().getType() != prop.getType()) {
            return false;
        }
        container.setData(prop.getId(), value);
        return true;
    }
    
    public void disconnect() {
        this.conversationTracker.abandonAllConversations();
        super.perm.clearPermissions();
    }
    
    @Override
    public boolean isFlying() {
        return this.getHandle().getAbilities().flying;
    }
    
    @Override
    public void setFlying(final boolean value) {
        final boolean needsUpdate = this.getHandle().getAbilities().flying != value;
        if (!this.getAllowFlight()) {
            Preconditions.checkArgument(!value, (Object)"Player is not allowed to fly (check #getAllowFlight())");
        }
        this.getHandle().getAbilities().flying = value;
        if (needsUpdate) {
            this.getHandle().onUpdateAbilities();
        }
    }
    
    @Override
    public boolean getAllowFlight() {
        return this.getHandle().getAbilities().mayfly;
    }
    
    @Override
    public void setAllowFlight(final boolean value) {
        if (this.isFlying() && !value) {
            this.getHandle().getAbilities().flying = false;
        }
        this.getHandle().getAbilities().mayfly = value;
        this.getHandle().onUpdateAbilities();
    }
    
    @Override
    public void setFlyingFallDamage(final TriState flyingFallDamage) {
        this.getHandle().flyingFallDamage = flyingFallDamage;
    }
    
    @Override
    public TriState hasFlyingFallDamage() {
        return this.getHandle().flyingFallDamage;
    }
    
    @Override
    public void setFlySpeed(final float value) {
        this.validateSpeed(value);
        final ServerPlayer player = this.getHandle();
        player.getAbilities().flyingSpeed = value / 2.0f;
        player.onUpdateAbilities();
    }
    
    @Override
    public void setWalkSpeed(final float value) {
        this.validateSpeed(value);
        final ServerPlayer player = this.getHandle();
        player.getAbilities().walkingSpeed = value / 2.0f;
        player.onUpdateAbilities();
        this.getHandle().getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(player.getAbilities().walkingSpeed);
    }
    
    @Override
    public float getFlySpeed() {
        return this.getHandle().getAbilities().flyingSpeed * 2.0f;
    }
    
    @Override
    public float getWalkSpeed() {
        return this.getHandle().getAbilities().walkingSpeed * 2.0f;
    }
    
    private void validateSpeed(final float value) {
        Preconditions.checkArgument(value <= 1.0f && value >= -1.0f, "Speed value (%s) need to be between -1f and 1f", (Object)value);
    }
    
    @Override
    public void setMaxHealth(final double amount) {
        super.setMaxHealth(amount);
        this.health = Math.min(this.health, amount);
        this.getHandle().cachedFloatHealth = (float)this.health;
        this.getHandle().resetSentInfo();
    }
    
    @Override
    public void resetMaxHealth() {
        super.resetMaxHealth();
        this.getHandle().resetSentInfo();
    }
    
    @Override
    public CraftScoreboard getScoreboard() {
        return super.server.getScoreboardManager().getPlayerBoard(this);
    }
    
    public CraftScoreboard getScoreboardOverride() {
        return this.scoreboardOverride;
    }
    
    public void setScoreboardOverride(final CraftScoreboard scoreboardOverride) {
        this.scoreboardOverride = scoreboardOverride;
    }
    
    @Override
    public void setScoreboard(final Scoreboard scoreboard) {
        Preconditions.checkArgument(scoreboard != null, (Object)"Scoreboard cannot be null");
        Preconditions.checkState(this.getHandle().connection != null, (Object)"Cannot set scoreboard yet (invalid player connection)");
        if (scoreboard instanceof final CraftScoreboard craftScoreboard) {
            super.server.getScoreboardManager().setPlayerBoard(this, craftScoreboard);
            return;
        }
        throw new IllegalArgumentException("Cannot set player scoreboard to an unregistered Scoreboard");
    }
    
    @Override
    public void setHealthScale(final double value) {
        Preconditions.checkArgument(value > 0.0, "Health value (%s) must be greater than 0", (Object)value);
        this.healthScale = value;
        this.scaledHealth = true;
        this.updateScaledHealth();
    }
    
    @Override
    public double getHealthScale() {
        return this.healthScale;
    }
    
    @Override
    public void setHealthScaled(final boolean scale) {
        final boolean scaledHealth = this.scaledHealth;
        this.scaledHealth = scale;
        if (scaledHealth != scale) {
            this.updateScaledHealth();
        }
    }
    
    @Override
    public boolean isHealthScaled() {
        return this.scaledHealth;
    }
    
    public float getScaledHealth() {
        return (float)(this.isHealthScaled() ? (this.getHealth() * this.getHealthScale() / this.getMaxHealth()) : this.getHealth());
    }
    
    @Override
    public double getHealth() {
        return this.health;
    }
    
    public void setRealHealth(final double health) {
        if (Double.isNaN(health)) {
            return;
        }
        this.health = health;
        this.getHandle().cachedFloatHealth = (float)this.health;
    }
    
    public void updateScaledHealth() {
        this.updateScaledHealth(true);
    }
    
    public void updateScaledHealth(final boolean sendHealth) {
        if (this.getHandle().connection != null) {
            this.getHandle().connection.send(new ClientboundUpdateAttributesPacket(this.getHandle().getId(), Set.of(this.getScaledMaxHealth())));
            if (sendHealth) {
                this.sendHealthUpdate();
            }
        }
        this.getHandle().getEntityData().set(net.minecraft.world.entity.LivingEntity.DATA_HEALTH_ID, this.getScaledHealth());
        this.getHandle().maxHealthCache = this.getMaxHealth();
    }
    
    @Override
    public void sendHealthUpdate(final double health, final int foodLevel, final float saturation) {
        this.getHandle().connection.send(new ClientboundSetHealthPacket((float)health, foodLevel, saturation));
    }
    
    @Override
    public void sendHealthUpdate() {
        final FoodData foodData = this.getHandle().getFoodData();
        final ClientboundSetHealthPacket packet = new ClientboundSetHealthPacket(this.getScaledHealth(), foodData.getFoodLevel(), foodData.getSaturationLevel());
        if (this.getHandle().queueHealthUpdatePacket) {
            this.getHandle().queuedHealthUpdatePacket = packet;
        }
        else {
            this.getHandle().connection.send(packet);
        }
    }
    
    public void injectScaledMaxHealth(final Collection<AttributeInstance> collection, final boolean force) {
        if (!this.scaledHealth && !force) {
            return;
        }
        final Iterator<AttributeInstance> iterator = collection.iterator();
        while (iterator.hasNext()) {
            final AttributeInstance genericInstance = iterator.next();
            if (genericInstance != null && genericInstance.getAttribute() == Attributes.MAX_HEALTH) {
                iterator.remove();
                break;
            }
        }
        collection.add(this.getScaledMaxHealth());
    }
    
    public AttributeInstance getScaledMaxHealth() {
        final AttributeInstance dummy = new AttributeInstance(Attributes.MAX_HEALTH, attribute -> {});
        double healthMod = this.scaledHealth ? this.healthScale : this.getMaxHealth();
        if (healthMod >= 3.4028234663852886E38 || healthMod <= 0.0) {
            healthMod = 20.0;
            this.getServer().getLogger().warning(this.getName() + " tried to crash the server with a large health attribute");
        }
        dummy.setBaseValue(healthMod);
        return dummy;
    }
    
    @Override
    public Entity getSpectatorTarget() {
        final net.minecraft.world.entity.Entity followed = this.getHandle().getCamera();
        return (followed == this.getHandle()) ? null : followed.getBukkitEntity();
    }
    
    @Override
    public void setSpectatorTarget(final Entity entity) {
        Preconditions.checkArgument(this.getGameMode() == GameMode.SPECTATOR, (Object)"Player must be in spectator mode");
        this.getHandle().setCamera((entity == null) ? null : ((CraftEntity)entity).getHandle());
    }
    
    @Override
    public void sendTitle(final String title, final String subtitle) {
        this.sendTitle(title, subtitle, 10, 70, 20);
    }
    
    @Override
    public void sendTitle(final String title, final String subtitle, final int fadeIn, final int stay, final int fadeOut) {
        final ClientboundSetTitlesAnimationPacket times = new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut);
        this.getHandle().connection.send(times);
        if (title != null) {
            final ClientboundSetTitleTextPacket packetTitle = new ClientboundSetTitleTextPacket(CraftChatMessage.fromString(title)[0]);
            this.getHandle().connection.send(packetTitle);
        }
        if (subtitle != null) {
            final ClientboundSetSubtitleTextPacket packetSubtitle = new ClientboundSetSubtitleTextPacket(CraftChatMessage.fromString(subtitle)[0]);
            this.getHandle().connection.send(packetSubtitle);
        }
    }
    
    @Override
    public void resetTitle() {
        final ClientboundClearTitlesPacket packet = new ClientboundClearTitlesPacket(true);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public <T> void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, final T data, final boolean force) {
        final ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(CraftParticle.createParticleParam(particle, data), force, false, x, y, z, (float)offsetX, (float)offsetY, (float)offsetZ, (float)extra, count);
        this.getHandle().connection.send(packet);
    }
    
    @Override
    public AdvancementProgress getAdvancementProgress(final Advancement advancement) {
        Preconditions.checkArgument(advancement != null, (Object)"advancement");
        final CraftAdvancement craft = (CraftAdvancement)advancement;
        final PlayerAdvancements data = this.getHandle().getAdvancements();
        final net.minecraft.advancements.AdvancementProgress progress = data.getOrStartProgress(craft.getHandle());
        return new CraftAdvancementProgress(craft, data, progress);
    }
    
    @Override
    public int getClientViewDistance() {
        return (this.getHandle().requestedViewDistance() == 0) ? Bukkit.getViewDistance() : this.getHandle().requestedViewDistance();
    }
    
    @Override
    public Locale locale() {
        return this.getHandle().adventure$locale;
    }
    
    @Override
    public int getPing() {
        if (this.getHandle().connection == null) {
            throw new UnsupportedOperationException("Too early to call this method at this stage");
        }
        return this.getHandle().connection.latency();
    }
    
    @Override
    public String getLocale() {
        final String locale = this.getHandle().language;
        return (locale != null) ? locale : "en_us";
    }
    
    @Override
    public void setAffectsSpawning(final boolean affects) {
        this.getHandle().affectsSpawning = affects;
    }
    
    @Override
    public boolean getAffectsSpawning() {
        return this.getHandle().affectsSpawning;
    }
    
    @Override
    public void updateCommands() {
        if (this.getHandle().connection == null) {
            return;
        }
        super.server.getServer().getCommands().sendCommands(this.getHandle());
    }
    
    @Override
    public void openSign(final Sign sign, final Side side) {
        CraftSign.openSign(sign, this, side);
    }
    
    @Override
    public void openVirtualSign(final Position block, final Side side) {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundOpenSignEditorPacket(MCUtil.toBlockPos(block), side == Side.FRONT));
    }
    
    @Override
    public void showDemoScreen() {
        if (this.getHandle().connection == null) {
            return;
        }
        this.getHandle().connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 0.0f));
    }
    
    @Override
    public boolean isAllowingServerListings() {
        return this.getHandle().allowsListing();
    }
    
    @Override
    public Component displayName() {
        return this.getHandle().adventure$displayName;
    }
    
    @Override
    public void displayName(final Component displayName) {
        this.getHandle().adventure$displayName = ((displayName != null) ? displayName : Component.text(this.getName()));
        this.getHandle().displayName = null;
    }
    
    public void deleteMessage(final SignedMessage.Signature signature) {
        if (this.getHandle().connection == null) {
            return;
        }
        final MessageSignature sig = new MessageSignature(signature.bytes());
        this.getHandle().connection.send(new ClientboundDeleteChatPacket(new MessageSignature.Packed(sig)));
    }
    
    private net.minecraft.network.chat.ChatType.Bound toHandle(final ChatType.Bound boundChatType) {
        final Registry<net.minecraft.network.chat.ChatType> chatTypeRegistry = this.getHandle().level().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends net.minecraft.network.chat.ChatType>>)Registries.CHAT_TYPE);
        return new net.minecraft.network.chat.ChatType.Bound(chatTypeRegistry.getOrThrow(ResourceKey.create((ResourceKey<? extends Registry<net.minecraft.network.chat.ChatType>>)Registries.CHAT_TYPE, PaperAdventure.asVanilla(boundChatType.type().key()))), PaperAdventure.asVanilla(boundChatType.name()), Optional.ofNullable(PaperAdventure.asVanilla(boundChatType.target())));
    }
    
    public void sendMessage(final Component message, final ChatType.Bound boundChatType) {
        if (this.getHandle().connection == null) {
            return;
        }
        final net.minecraft.network.chat.Component component = PaperAdventure.asVanilla(message);
        this.getHandle().sendChatMessage(new OutgoingChatMessage.Disguised(component), this.getHandle().isTextFilteringEnabled(), this.toHandle(boundChatType));
    }
    
    public void sendMessage(final SignedMessage signedMessage, final ChatType.Bound boundChatType) {
        if (this.getHandle().connection == null) {
            return;
        }
        if (signedMessage instanceof final PlayerChatMessage.AdventureView view) {
            this.getHandle().sendChatMessage(OutgoingChatMessage.create(view.playerChatMessage()), this.getHandle().isTextFilteringEnabled(), this.toHandle(boundChatType));
            return;
        }
        final Component message = (signedMessage.unsignedContent() == null) ? Component.text(signedMessage.message()) : signedMessage.unsignedContent();
        if (signedMessage.isSystem()) {
            this.sendMessage(message, boundChatType);
        }
        else {
            super.sendMessage(signedMessage, boundChatType);
        }
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public void sendMessage(final Identity identity, final Component message, final MessageType type) {
        if (this.getHandle().connection == null) {
            return;
        }
        final Registry<net.minecraft.network.chat.ChatType> chatTypeRegistry = this.getHandle().level().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends net.minecraft.network.chat.ChatType>>)Registries.CHAT_TYPE);
        this.getHandle().connection.send(new ClientboundSystemChatPacket(message, false));
    }
    
    public void sendActionBar(final Component message) {
        final ClientboundSetActionBarTextPacket packet = new ClientboundSetActionBarTextPacket(PaperAdventure.asVanillaNullToEmpty(message));
        this.getHandle().connection.send(packet);
    }
    
    public void sendPlayerListHeader(final Component header) {
        this.playerListHeader = header;
        this.adventure$sendPlayerListHeaderAndFooter();
    }
    
    public void sendPlayerListFooter(final Component footer) {
        this.playerListFooter = footer;
        this.adventure$sendPlayerListHeaderAndFooter();
    }
    
    public void sendPlayerListHeaderAndFooter(final Component header, final Component footer) {
        this.playerListHeader = header;
        this.playerListFooter = footer;
        this.adventure$sendPlayerListHeaderAndFooter();
    }
    
    private void adventure$sendPlayerListHeaderAndFooter() {
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        if (connection == null) {
            return;
        }
        final ClientboundTabListPacket packet = new ClientboundTabListPacket(PaperAdventure.asVanillaNullToEmpty(this.playerListHeader), PaperAdventure.asVanillaNullToEmpty(this.playerListFooter));
        connection.send(packet);
    }
    
    public void showTitle(final net.kyori.adventure.title.Title title) {
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        final net.kyori.adventure.title.Title.Times times = title.times();
        if (times != null) {
            connection.send(new ClientboundSetTitlesAnimationPacket(ticks(times.fadeIn()), ticks(times.stay()), ticks(times.fadeOut())));
        }
        final ClientboundSetSubtitleTextPacket sp = new ClientboundSetSubtitleTextPacket(PaperAdventure.asVanilla(title.subtitle()));
        connection.send(sp);
        final ClientboundSetTitleTextPacket tp = new ClientboundSetTitleTextPacket(PaperAdventure.asVanilla(title.title()));
        connection.send(tp);
    }
    
    public <T> void sendTitlePart(final TitlePart<T> part, final T value) {
        Preconditions.checkArgument(part != null, (Object)"part cannot be null");
        Preconditions.checkArgument(value != null, (Object)"value cannot be null");
        if (part == TitlePart.TITLE) {
            final ClientboundSetTitleTextPacket tp = new ClientboundSetTitleTextPacket(PaperAdventure.asVanilla((Component)value));
            this.getHandle().connection.send(tp);
        }
        else if (part == TitlePart.SUBTITLE) {
            final ClientboundSetSubtitleTextPacket sp = new ClientboundSetSubtitleTextPacket(PaperAdventure.asVanilla((Component)value));
            this.getHandle().connection.send(sp);
        }
        else {
            if (part != TitlePart.TIMES) {
                throw new IllegalArgumentException("Unknown TitlePart");
            }
            final net.kyori.adventure.title.Title.Times times = (net.kyori.adventure.title.Title.Times)value;
            this.getHandle().connection.send(new ClientboundSetTitlesAnimationPacket(ticks(times.fadeIn()), ticks(times.stay()), ticks(times.fadeOut())));
        }
    }
    
    private static int ticks(final Duration duration) {
        if (duration == null) {
            return -1;
        }
        return (int)(duration.toMillis() / 50L);
    }
    
    public void clearTitle() {
        this.getHandle().connection.send(new ClientboundClearTitlesPacket(false));
    }
    
    @Override
    public Iterable<? extends BossBar> activeBossBars() {
        if (this.activeBossBars != null) {
            return (Iterable<? extends BossBar>)Collections.unmodifiableSet((Set<?>)this.activeBossBars);
        }
        return (Iterable<? extends BossBar>)Set.of();
    }
    
    public void showBossBar(final BossBar bar) {
        BossBarImplementation.get(bar, BossBarImplementationImpl.class).playerShow(this);
        if (this.activeBossBars == null) {
            this.activeBossBars = new HashSet<BossBar>();
        }
        this.activeBossBars.add(bar);
    }
    
    public void hideBossBar(final BossBar bar) {
        BossBarImplementation.get(bar, BossBarImplementationImpl.class).playerHide(this);
        if (this.activeBossBars != null) {
            this.activeBossBars.remove(bar);
            if (this.activeBossBars.isEmpty()) {
                this.activeBossBars = null;
            }
        }
    }
    
    public void playSound(final net.kyori.adventure.sound.Sound sound) {
        final Vec3 pos = this.getHandle().position();
        this.playSound(sound, pos.x, pos.y, pos.z);
    }
    
    public void playSound(final net.kyori.adventure.sound.Sound sound, final double x, final double y, final double z) {
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        final OptionalLong seed = sound.seed();
        final RandomSource random = this.getHandle().getRandom();
        Objects.requireNonNull(random);
        connection.send(PaperAdventure.asSoundPacket(sound, x, y, z, seed.orElseGet(random::nextLong), null));
    }
    
    public void playSound(final net.kyori.adventure.sound.Sound sound, final net.kyori.adventure.sound.Sound.Emitter emitter) {
        net.minecraft.world.entity.Entity entity;
        if (emitter == net.kyori.adventure.sound.Sound.Emitter.self()) {
            entity = this.getHandle();
        }
        else {
            if (!(emitter instanceof CraftEntity)) {
                throw new IllegalArgumentException("Sound emitter must be an Entity or self(), but was: " + String.valueOf(emitter));
            }
            final CraftEntity craftEntity = (CraftEntity)emitter;
            entity = craftEntity.getHandle();
        }
        final ServerGamePacketListenerImpl connection = this.getHandle().connection;
        final net.minecraft.world.entity.Entity emitter2 = entity;
        final OptionalLong seed = sound.seed();
        final RandomSource random = this.getHandle().getRandom();
        Objects.requireNonNull(random);
        connection.send(PaperAdventure.asSoundPacket(sound, emitter2, seed.orElseGet(random::nextLong), null));
    }
    
    public void stopSound(final SoundStop stop) {
        this.getHandle().connection.send(new ClientboundStopSoundPacket(PaperAdventure.asVanillaNullable(stop.sound()), PaperAdventure.asVanillaNullable(stop.source())));
    }
    
    @Override
    public void openBook(final ItemStack book) {
        Preconditions.checkArgument(book != null, (Object)"ItemStack cannot be null");
        Preconditions.checkArgument(book.hasData(DataComponentTypes.WRITTEN_BOOK_CONTENT), (Object)"ItemStack must have a 'written_book_content' component");
        final net.minecraft.world.item.ItemStack bookItem = CraftItemStack.asNMSCopy(book);
        final ServerPlayer serverPlayer = this.getHandle();
        WrittenBookContent.resolveForItem(bookItem, serverPlayer.createCommandSourceStack(), serverPlayer);
        this.sendBookOpen(bookItem);
    }
    
    public void openBook(final Book book) {
        final ItemStack mutatedItem = ItemType.WRITTEN_BOOK.createItemStack();
        mutatedItem.setData(DataComponentTypes.WRITTEN_BOOK_CONTENT, io.papermc.paper.datacomponent.item.WrittenBookContent.writtenBookContent("", "").addPages(book.pages()));
        this.sendBookOpen(CraftItemStack.unwrap(mutatedItem));
    }
    
    private void sendBookOpen(final net.minecraft.world.item.ItemStack bookItem) {
        final net.minecraft.world.item.ItemStack selectedItem = this.getHandle().getInventory().getSelectedItem();
        final int slot = this.getHandle().getInventory().getSelectedSlot();
        this.getHandle().connection.send(new ClientboundBundlePacket((Iterable<Packet<? super ClientGamePacketListener>>)List.of(new ClientboundSetPlayerInventoryPacket(slot, bookItem), new ClientboundOpenBookPacket(InteractionHand.MAIN_HAND), new ClientboundSetPlayerInventoryPacket(slot, selectedItem))));
    }
    
    @Override
    public Pointers pointers() {
        return CraftPlayer.POINTERS_SUPPLIER.view(this);
    }
    
    @Override
    public float getCooldownPeriod() {
        return this.getHandle().getCurrentItemAttackStrengthDelay();
    }
    
    @Override
    public float getCooledAttackStrength(final float adjustTicks) {
        return this.getHandle().getAttackStrengthScale(adjustTicks);
    }
    
    @Override
    public void resetCooldown() {
        this.getHandle().resetAttackStrengthTicker();
    }
    
    @Override
    public String getClientBrandName() {
        return this.getHandle().connection.playerBrand;
    }
    
    @Override
    public void showElderGuardian(final boolean silent) {
        if (this.getHandle().connection != null) {
            this.getHandle().connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, silent ? 0.0f : 1.0f));
        }
    }
    
    @Override
    public int getWardenWarningCooldown() {
        return this.getHandle().wardenSpawnTracker.cooldownTicks;
    }
    
    @Override
    public void setWardenWarningCooldown(final int cooldown) {
        this.getHandle().wardenSpawnTracker.cooldownTicks = Math.max(cooldown, 0);
    }
    
    @Override
    public int getWardenTimeSinceLastWarning() {
        return this.getHandle().wardenSpawnTracker.ticksSinceLastWarning;
    }
    
    @Override
    public void setWardenTimeSinceLastWarning(final int time) {
        this.getHandle().wardenSpawnTracker.ticksSinceLastWarning = time;
    }
    
    @Override
    public int getWardenWarningLevel() {
        return this.getHandle().wardenSpawnTracker.getWarningLevel();
    }
    
    @Override
    public void setWardenWarningLevel(final int warningLevel) {
        this.getHandle().wardenSpawnTracker.setWarningLevel(warningLevel);
    }
    
    @Override
    public void increaseWardenWarningLevel() {
        this.getHandle().wardenSpawnTracker.increaseWarningLevel();
    }
    
    @Override
    public Duration getIdleDuration() {
        return Duration.ofMillis(Util.getMillis() - this.getHandle().getLastActionTime());
    }
    
    @Override
    public void resetIdleDuration() {
        this.getHandle().resetLastActionTime();
    }
    
    @Override
    public Set<Long> getSentChunkKeys() {
        AsyncCatcher.catchOp("accessing sent chunks");
        return FeatureHooks.getSentChunkKeys(this.getHandle());
    }
    
    @Override
    public Set<Chunk> getSentChunks() {
        AsyncCatcher.catchOp("accessing sent chunks");
        return FeatureHooks.getSentChunks(this.getHandle());
    }
    
    @Override
    public boolean isChunkSent(final long chunkKey) {
        AsyncCatcher.catchOp("accessing sent chunks");
        return FeatureHooks.isChunkSent(this.getHandle(), chunkKey);
    }
    
    @Override
    public Player.Spigot spigot() {
        return this.spigot;
    }
    
    @Override
    public int getViewDistance() {
        return PlatformHooks.get().getViewDistance(this.getHandle());
    }
    
    @Override
    public void setViewDistance(final int viewDistance) {
        FeatureHooks.setViewDistance(this.getHandle(), viewDistance);
    }
    
    @Override
    public int getSimulationDistance() {
        return PlatformHooks.get().getTickViewDistance(this.getHandle());
    }
    
    @Override
    public void setSimulationDistance(final int simulationDistance) {
        FeatureHooks.setSimulationDistance(this.getHandle(), simulationDistance);
    }
    
    @Override
    public int getSendViewDistance() {
        return PlatformHooks.get().getSendViewDistance(this.getHandle());
    }
    
    @Override
    public void setSendViewDistance(final int viewDistance) {
        FeatureHooks.setSendViewDistance(this.getHandle(), viewDistance);
    }
    
    @Override
    public void sendEntityEffect(final EntityEffect effect, final Entity target) {
        if (this.getHandle().connection == null) {
            return;
        }
        Preconditions.checkArgument(effect.isApplicableTo(target), (Object)"Entity effect cannot apply to the target");
        this.getHandle().connection.send(new ClientboundEntityEventPacket(((CraftEntity)target).getHandle(), effect.getData()));
    }
    
    @Override
    public PlayerGiveResult give(final Collection<ItemStack> items, final boolean dropIfFull) {
        Preconditions.checkArgument(items != null, (Object)"items cannot be null");
        if (items.isEmpty()) {
            return PaperPlayerGiveResult.EMPTY;
        }
        for (final ItemStack item : items) {
            Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
            Preconditions.checkArgument(!item.isEmpty(), (Object)"ItemStack cannot be empty");
            Preconditions.checkArgument(item.getAmount() <= item.getMaxStackSize(), (Object)"ItemStack amount cannot be greater than its max stack size");
        }
        final ServerPlayer handle = this.getHandle();
        final ImmutableList.Builder<Item> drops = ImmutableList.builder();
        final ImmutableList.Builder<ItemStack> leftovers = ImmutableList.builder();
        for (final ItemStack item2 : items) {
            final net.minecraft.world.item.ItemStack nmsStack = CraftItemStack.asNMSCopy(item2);
            final boolean added = handle.getInventory().add(nmsStack);
            if (added && nmsStack.isEmpty()) {
                continue;
            }
            leftovers.add(CraftItemStack.asBukkitCopy(nmsStack));
            if (!dropIfFull) {
                continue;
            }
            final ItemEntity entity = handle.drop(nmsStack, false, true);
            if (entity == null) {
                continue;
            }
            drops.add((Item)entity.getBukkitEntity());
        }
        handle.containerMenu.broadcastChanges();
        return new PaperPlayerGiveResult(leftovers.build(), drops.build());
    }
    
    @Override
    public float getSidewaysMovement() {
        final boolean leftMovement = this.getHandle().getLastClientInput().left();
        final boolean rightMovement = this.getHandle().getLastClientInput().right();
        return (leftMovement == rightMovement) ? 0.0f : (leftMovement ? 1.0f : -1.0f);
    }
    
    @Override
    public float getForwardsMovement() {
        final boolean forwardMovement = this.getHandle().getLastClientInput().forward();
        final boolean backwardMovement = this.getHandle().getLastClientInput().backward();
        return (forwardMovement == backwardMovement) ? 0.0f : (forwardMovement ? 1.0f : -1.0f);
    }
    
    @Override
    public int getDeathScreenScore() {
        return this.getHandle().getScore();
    }
    
    @Override
    public void setDeathScreenScore(final int score) {
        this.getHandle().setScore(score);
    }
    
    @Override
    public PlayerGameConnection getConnection() {
        return this.getHandle().connection.playerGameConnection;
    }
    
    public void setOriginalAppearance(final SilveraSkinProfile originalAppearance) {
        this.originalAppearance = originalAppearance;
    }
    
    @Override
    public boolean disguise(final SilveraSkinProfile disguise) {
        if (this.isDisguised() || super.server.getHandle().getPlayerByName(disguise.username()) != null) {
            return false;
        }
        final CraftPlayerProfile disguiseProfile = new CraftPlayerProfile(this.getUniqueId(), disguise.username());
        disguiseProfile.setProperty("textures", new Property("textures", disguise.texture(), disguise.signature()));
        if (this.getHandle().sentListPacket) {
            this.setPlayerProfile(disguiseProfile);
            super.server.getHandle().getPlayersByName().remove(this.originalAppearance.username().toLowerCase(Locale.ROOT));
            super.server.getHandle().getPlayersByName().put(disguise.username().toLowerCase(Locale.ROOT), this.getHandle());
        }
        this.disguise = disguise;
        this.setDisplayName(disguise.username());
        return true;
    }
    
    @Override
    public SilveraSkinProfile undisguise() {
        if (!this.isDisguised()) {
            return null;
        }
        final SilveraSkinProfile oldDisguise = this.disguise;
        final SilveraSkinProfile temp = this.originalAppearance;
        this.originalAppearance = oldDisguise;
        this.disguise = null;
        this.disguise(temp);
        this.disguise = null;
        this.originalAppearance = temp;
        return oldDisguise;
    }
    
    @Override
    public SilveraSkinProfile getDisguise() {
        return this.disguise;
    }
    
    @Override
    public boolean isDisguised() {
        return this.disguise != null;
    }
    
    @NotNull
    @Override
    public String getMojangName() {
        return this.originalAppearance.username();
    }
    
    @NotNull
    @Override
    public SilveraSkinProfile getMojangProfile() {
        return this.originalAppearance;
    }
    
    @Override
    public boolean isDamageable() {
        final GameMode gameMode = this.getGameMode();
        return gameMode.equals(GameMode.SURVIVAL) || gameMode.equals(GameMode.ADVENTURE);
    }
    
    @Override
    public boolean hasContainerOpen() {
        return this.getHandle().hasContainerOpen();
    }
    
    @Override
    public void setCanWalkOnSnow(final boolean canWalkOnSnow) {
        this.getHandle().canWalkOnSnow = canWalkOnSnow;
    }
    
    @Override
    public boolean canWalkOnSnow() {
        return this.getHandle().canWalkOnSnow;
    }
    
    @Override
    public void setRegenProperties(final RegenerationEffectProperties properties) {
        this.getHandle().regenProperties = properties;
    }
    
    @Override
    public void setHopliteBot(final boolean isHopliteBot) {
        this.getHandle().isAHopliteBot = isHopliteBot;
    }
    
    @Override
    public boolean isHopliteBot() {
        return this.getHandle().isAHopliteBot;
    }
    
    @Override
    public Entity releaseLeftShoulderEntity() {
        if (!this.getHandle().getShoulderEntityLeft().isEmpty()) {
            final net.minecraft.world.entity.Entity entity = this.getHandle().releaseLeftShoulderEntity();
            if (entity != null) {
                return entity.getBukkitEntity();
            }
        }
        return null;
    }
    
    @Override
    public Entity releaseRightShoulderEntity() {
        if (!this.getHandle().getShoulderEntityRight().isEmpty()) {
            final net.minecraft.world.entity.Entity entity = this.getHandle().releaseRightShoulderEntity();
            if (entity != null) {
                return entity.getBukkitEntity();
            }
        }
        return null;
    }
    
    @Override
    public Entity getShoulderEntityLeft() {
        if (!this.getHandle().getShoulderEntityLeft().isEmpty()) {
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.getHandle().problemPath(), CraftPlayer.LOGGER)) {
                return net.minecraft.world.entity.EntityType.create(TagValueInput.create(scopedCollector.forChild(() -> ".shoulder"), this.getHandle().registryAccess(), this.getHandle().getShoulderEntityLeft()), this.getHandle().level(), EntitySpawnReason.LOAD).map((Function<? super net.minecraft.world.entity.Entity, ? extends Entity>)net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
            }
        }
        return null;
    }
    
    @Override
    public void setShoulderEntityLeft(final Entity entity) {
        if (entity != null) {
            Preconditions.checkArgument(((CraftEntity)entity).getHandle().getType().canSerialize(), "Cannot set entity of type %s as a shoulder entity", entity.getType().getKey());
        }
        this.getHandle().setShoulderEntityLeft((entity == null) ? new CompoundTag() : ((CraftEntity)entity).save());
        if (entity != null) {
            entity.remove();
        }
    }
    
    @Override
    public Entity getShoulderEntityRight() {
        if (!this.getHandle().getShoulderEntityRight().isEmpty()) {
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.getHandle().problemPath(), CraftPlayer.LOGGER)) {
                return net.minecraft.world.entity.EntityType.create(TagValueInput.create(scopedCollector.forChild(() -> ".shoulder"), this.getHandle().registryAccess(), this.getHandle().getShoulderEntityRight()), this.getHandle().level(), EntitySpawnReason.LOAD).map((Function<? super net.minecraft.world.entity.Entity, ? extends Entity>)net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
            }
        }
        return null;
    }
    
    @Override
    public void setShoulderEntityRight(final Entity entity) {
        if (entity != null) {
            Preconditions.checkArgument(((CraftEntity)entity).getHandle().getType().canSerialize(), "Cannot set entity of type %s as a shoulder entity", entity.getType().getKey());
        }
        this.getHandle().setShoulderEntityRight((entity == null) ? new CompoundTag() : ((CraftEntity)entity).save());
        if (entity != null) {
            entity.remove();
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        POINTERS_SUPPLIER = PointersSupplier.builder().parent((PointersSupplier<? super Object>)CraftEntity.POINTERS_SUPPLIER).resolving(Identity.NAME, Player::getName).resolving(Identity.DISPLAY_NAME, Player::displayName).resolving(Identity.LOCALE, Player::locale).build();
        pluginWeakReferences = new WeakHashMap<Plugin, WeakReference<Plugin>>();
    }
    
    record ChunkSectionChanges(ShortSet positions, List<BlockState> blockData) {
        public ChunkSectionChanges {
            this((ShortSet)new ShortArraySet(), new ArrayList<BlockState>());
        }
    }
}
