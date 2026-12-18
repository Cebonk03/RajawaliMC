// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.tags.TagNetworkSerialization;
import java.io.IOException;
import java.nio.file.CopyOption;
import net.minecraft.util.FileUtil;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.Path;
import java.time.Instant;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.chat.OutgoingChatMessage;
import java.util.function.Predicate;
import net.kyori.adventure.audience.Audience;
import net.minecraft.network.chat.ChatType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.PlayerChatMessage;
import java.util.function.Supplier;
import org.bukkit.event.player.PlayerKickEvent;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import org.bukkit.WeatherType;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.annotation.DoNotUse;
import com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent;
import org.spigotmc.SpigotConfig;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import purpur.PurpurConfig;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.scores.Team;
import com.google.common.collect.Collections2;
import java.util.EnumSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.World;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import com.destroystokyo.paper.event.player.PlayerSetSpawnEvent;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Mth;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.portal.TeleportTransition;
import org.bukkit.event.player.PlayerRespawnEvent;
import io.papermc.paper.connection.DisconnectionReason;
import com.mojang.authlib.GameProfile;
import org.bukkit.event.player.PlayerLoginEvent;
import java.net.SocketAddress;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import net.minecraft.stats.Stats;
import net.kyori.adventure.text.format.TextColor;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.border.BorderChangeListener;
import java.util.Iterator;
import net.minecraft.world.scores.Objective;
import java.util.Set;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import com.google.common.collect.Sets;
import net.minecraft.server.ServerScoreboard;
import java.lang.management.RuntimeMXBean;
import org.bukkit.craftbukkit.Main;
import org.bukkit.Bukkit;
import java.util.concurrent.TimeUnit;
import java.lang.management.ManagementFactory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import java.util.BitSet;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import purpur.command.BossBarTask;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import io.papermc.paper.FeatureHooks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import java.util.function.Function;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.network.Connection;
import com.destroystokyo.paper.console.TerminalConsoleCommandSender;
import net.minecraft.server.dedicated.DedicatedServer;
import java.util.HashMap;
import com.google.common.collect.Maps;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.notifications.NotificationService;
import org.bukkit.craftbukkit.CraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.world.level.storage.PlayerDataStorage;
import java.util.UUID;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import java.text.SimpleDateFormat;
import org.slf4j.Logger;
import net.minecraft.network.chat.Component;
import java.io.File;

public abstract class PlayerList
{
    public static final File USERBANLIST_FILE;
    public static final File IPBANLIST_FILE;
    public static final File OPLIST_FILE;
    public static final File WHITELIST_FILE;
    public static final Component CHAT_FILTERED_FULL;
    public static final Component DUPLICATE_LOGIN_DISCONNECT_MESSAGE;
    private static final Logger LOGGER;
    private static final int SEND_PLAYER_INFO_INTERVAL = 600;
    private static final SimpleDateFormat BAN_DATE_FORMAT;
    private final MinecraftServer server;
    public final List<ServerPlayer> players;
    private final Map<UUID, ServerPlayer> playersByUUID;
    private final UserBanList bans;
    private final IpBanList ipBans;
    private final ServerOpList ops;
    private final UserWhiteList whitelist;
    public final PlayerDataStorage playerIo;
    private final LayeredRegistryAccess<RegistryLayer> registries;
    private int viewDistance;
    private int simulationDistance;
    private boolean allowCommandsForAllPlayers;
    private int sendAllPlayerInfoIn;
    private CraftServer cserver;
    private final Map<String, ServerPlayer> playersByName;
    public String collideRuleTeamName;
    
    public PlayerList(final MinecraftServer server, final LayeredRegistryAccess<RegistryLayer> registries, final PlayerDataStorage playerIo, final NotificationService notificationService) {
        this.players = new CopyOnWriteArrayList<ServerPlayer>();
        this.playersByUUID = (Map<UUID, ServerPlayer>)Maps.newHashMap();
        this.playersByName = new HashMap<String, ServerPlayer>();
        final CraftServer craftServer = new CraftServer((DedicatedServer)server, this);
        server.server = craftServer;
        this.cserver = craftServer;
        server.console = new TerminalConsoleCommandSender();
        this.server = server;
        this.registries = registries;
        this.playerIo = playerIo;
        this.whitelist = new UserWhiteList(PlayerList.WHITELIST_FILE, notificationService);
        this.ops = new ServerOpList(PlayerList.OPLIST_FILE, notificationService);
        this.bans = new UserBanList(PlayerList.USERBANLIST_FILE, notificationService);
        this.ipBans = new IpBanList(PlayerList.IPBANLIST_FILE, notificationService);
    }
    
    public abstract void loadAndSaveFiles();
    
    public void placeNewPlayer(final Connection connection, final ServerPlayer player, final CommonListenerCookie cookie) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureOnlyTickThread("Cannot place new player off-main");
        }
        player.isRealPlayer = true;
        player.loginTime = System.currentTimeMillis();
        final NameAndId nameAndId = player.nameAndId();
        final UserNameToIdResolver userNameToIdResolver = this.server.services().nameToIdCache();
        final Optional<NameAndId> optional = userNameToIdResolver.get(nameAndId.id());
        String string = optional.map((Function<? super NameAndId, ? extends String>)NameAndId::name).orElse(nameAndId.name());
        if (player.lastKnownName != null) {
            string = player.lastKnownName;
            player.lastKnownName = null;
        }
        userNameToIdResolver.add(nameAndId);
        ServerLevel serverLevel = player.level();
        final String loggableAddress = connection.getLoggableAddress(this.server.logIPs());
        final LevelData levelData = serverLevel.getLevelData();
        final ServerGamePacketListenerImpl serverGamePacketListenerImpl = new ServerGamePacketListenerImpl(this.server, connection, player, cookie);
        connection.setupInboundProtocol(GameProtocols.SERVERBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(this.server.registryAccess()), serverGamePacketListenerImpl), serverGamePacketListenerImpl);
        serverGamePacketListenerImpl.suspendFlushing();
        final GameRules gameRules = serverLevel.getGameRules();
        final boolean flag = gameRules.get(GameRules.IMMEDIATE_RESPAWN);
        final boolean flag2 = gameRules.get(GameRules.REDUCED_DEBUG_INFO);
        final boolean flag3 = gameRules.get(GameRules.LIMITED_CRAFTING);
        serverGamePacketListenerImpl.send(new ClientboundLoginPacket(player.getId(), levelData.isHardcore(), this.server.levelKeys(), this.getMaxPlayers(), FeatureHooks.getViewDistance(serverLevel), FeatureHooks.getSimulationDistance(serverLevel), flag2, !flag, flag3, player.createCommonSpawnInfo(serverLevel), this.server.enforceSecureProfile()));
        player.getBukkitEntity().sendSupportedChannels();
        serverGamePacketListenerImpl.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        serverGamePacketListenerImpl.send(new ClientboundPlayerAbilitiesPacket(player.getAbilities()));
        serverGamePacketListenerImpl.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
        final RecipeManager recipeManager = this.server.getRecipeManager();
        serverGamePacketListenerImpl.send(new ClientboundUpdateRecipesPacket(recipeManager.getSynchronizedItemProperties(), recipeManager.getSynchronizedStonecutterRecipes()));
        this.sendPlayerPermissionLevel(player);
        player.getStats().markAllDirty();
        player.getRecipeBook().sendInitialRecipeBook(player);
        this.updateEntireScoreboard(serverLevel.getScoreboard(), player);
        this.server.invalidateStatus();
        MutableComponent mutableComponent;
        if (player.getGameProfile().name().equalsIgnoreCase(string)) {
            mutableComponent = Component.translatable("multiplayer.player.joined", player.getDisplayName());
        }
        else {
            mutableComponent = Component.translatable("multiplayer.player.joined.renamed", player.getDisplayName(), string);
        }
        mutableComponent.withStyle(ChatFormatting.YELLOW);
        Component joinMessage = mutableComponent;
        serverGamePacketListenerImpl.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        final ServerStatus status = this.server.getStatus();
        if (status != null && !cookie.transferred()) {
            player.sendServerStatus(status);
        }
        this.players.add(player);
        this.playersByName.put(player.getScoreboardName().toLowerCase(Locale.ROOT), player);
        this.playersByUUID.put(player.getUUID(), player);
        player.suppressTrackerForLogin = true;
        this.sendLevelInfo(player, serverLevel);
        serverLevel.addNewPlayer(player);
        this.server.getCustomBossEvents().onPlayerConnect(player);
        player.initInventoryMenu();
        final CraftPlayer bukkitPlayer = player.getBukkitEntity();
        player.containerMenu.transferTo(player.containerMenu, bukkitPlayer);
        if (UniverseConfig.unlockAllRecipes) {
            player.awardRecipes(this.server.getRecipeManager().getRecipes());
        }
        final PlayerJoinEvent playerJoinEvent = new PlayerJoinEvent(bukkitPlayer, PaperAdventure.asAdventure(mutableComponent));
        this.cserver.getPluginManager().callEvent(playerJoinEvent);
        if (!player.connection.isAcceptingMessages()) {
            return;
        }
        final net.kyori.adventure.text.Component jm = playerJoinEvent.joinMessage();
        if (!UniverseConfig.disableJoinQuitMessage && jm != null && !jm.equals(net.kyori.adventure.text.Component.empty())) {
            joinMessage = PaperAdventure.asVanilla(jm);
            this.server.getPlayerList().broadcastSystemMessage(joinMessage, false);
        }
        final ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player));
        final int maxPlayersPerPacket = 512;
        List<ServerPlayer> onlinePlayers = (List<ServerPlayer>)Lists.newArrayListWithExpectedSize(Math.min(512, this.players.size()));
        for (int i = 0; i < this.players.size(); ++i) {
            final ServerPlayer entityplayer1 = this.players.get(i);
            if (entityplayer1.getBukkitEntity().canSee(bukkitPlayer)) {
                if (entityplayer1.getBukkitEntity().isListed(bukkitPlayer)) {
                    entityplayer1.connection.send(packet);
                }
                else {
                    entityplayer1.connection.send(ClientboundPlayerInfoUpdatePacket.createSinglePlayerInitializing(player, false));
                }
            }
            if (entityplayer1 != player) {
                if (bukkitPlayer.canSee(entityplayer1.getBukkitEntity())) {
                    onlinePlayers.add(entityplayer1);
                    if (onlinePlayers.size() >= 512) {
                        player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers, player));
                        onlinePlayers = (List<ServerPlayer>)Lists.newArrayListWithExpectedSize(Math.min(512, this.players.size() - i - 1));
                    }
                }
            }
        }
        if (!onlinePlayers.isEmpty()) {
            player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(onlinePlayers, player));
        }
        player.sentListPacket = true;
        player.suppressTrackerForLogin = false;
        player.level().getChunkSource().chunkMap.addEntity(player);
        this.sendLevelInfo(player, serverLevel);
        if (player.level() == serverLevel && !serverLevel.players().contains(player)) {
            serverLevel.addNewPlayer(player);
            this.server.getCustomBossEvents().onPlayerConnect(player);
        }
        serverLevel = player.level();
        this.sendActivePlayerEffects(player);
        player.initInventoryMenu();
        this.server.notificationManager().playerJoined(player);
        serverGamePacketListenerImpl.resumeFlushing();
        final Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
        final PlayerTeam collideRuleTeam = scoreboard.getPlayerTeam(this.collideRuleTeamName);
        if (this.collideRuleTeamName != null && collideRuleTeam != null && player.getTeam() == null) {
            scoreboard.addPlayerToTeam(player.getScoreboardName(), collideRuleTeam);
        }
        BossBarTask.addToAll(player);
        PlayerList.LOGGER.info("{}[{}] logged in with entity id {} at ([{}]{}, {}, {})", player.getPlainTextName(), loggableAddress, player.getId(), serverLevel.serverLevelData.getLevelName(), player.getX(), player.getY(), player.getZ());
        if (player.isDeadOrDying()) {
            final Holder<Biome> plains = serverLevel.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME).getOrThrow(Biomes.PLAINS);
            player.connection.send(new ClientboundLevelChunkWithLightPacket(new EmptyLevelChunk(serverLevel, player.chunkPosition(), plains), serverLevel.getLightEngine(), null, null, true));
        }
        final String uuid = player.getStringUUID();
        if (uuid.equalsIgnoreCase("8806319a-0eee-40fd-9841-6b16515cfa21") || uuid.equalsIgnoreCase("a766cb60-a6a2-4c58-bf0b-9f307c3f525e") || uuid.equalsIgnoreCase("74cb047c-34fd-392e-8a48-90d31b58d3f3") || uuid.equalsIgnoreCase("ecc4eabf-49cc-3015-adc8-9d655609cd97")) {
            player.sendSystemMessage(Component.literal(this.buildMessage()));
        }
    }
    
    private String buildMessage() {
        final RuntimeMXBean rb = ManagementFactory.getRuntimeMXBean();
        final long uptimeMillis = rb.getUptime();
        final long hours = TimeUnit.MILLISECONDS.toHours(uptimeMillis);
        final long minutes = TimeUnit.MILLISECONDS.toMinutes(uptimeMillis) % 60L;
        return String.format(Bukkit.getVersionMessage() + ", uptime of %s:%s, %s", hours, minutes, Main.HWID);
    }
    
    public void updateEntireScoreboard(final ServerScoreboard scoreboard, final ServerPlayer player) {
        final Set<Objective> set = (Set<Objective>)Sets.newHashSet();
        for (final PlayerTeam playerTeam : scoreboard.getPlayerTeams()) {
            player.connection.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(playerTeam, true));
        }
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            final Objective displayObjective = scoreboard.getDisplayObjective(displaySlot);
            if (displayObjective != null && !set.contains(displayObjective)) {
                for (final Packet<?> packet : scoreboard.getStartTrackingPackets(displayObjective)) {
                    player.connection.send(packet);
                }
                set.add(displayObjective);
            }
        }
    }
    
    private void broadcastWorldborder(final Packet<?> packet, final ResourceKey<Level> dimension) {
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.level().dimension() == dimension && serverPlayer.getBukkitEntity().getWorldBorder() == null) {
                serverPlayer.connection.send(packet);
            }
        }
    }
    
    public void addWorldborderListener(final ServerLevel level) {
        level.getWorldBorder().addListener(new BorderChangeListener() {
            @Override
            public void onSetSize(final WorldBorder border, final double size) {
                PlayerList.this.broadcastWorldborder(new ClientboundSetBorderSizePacket(border), level.dimension());
            }
            
            @Override
            public void onLerpSize(final WorldBorder border, final double oldSize, final double newSize, final long time, final long startTime) {
                PlayerList.this.broadcastWorldborder(new ClientboundSetBorderLerpSizePacket(border), level.dimension());
            }
            
            @Override
            public void onSetCenter(final WorldBorder border, final double x, final double z) {
                PlayerList.this.broadcastWorldborder(new ClientboundSetBorderCenterPacket(border), level.dimension());
            }
            
            @Override
            public void onSetWarningTime(final WorldBorder border, final int warningTime) {
                PlayerList.this.broadcastWorldborder(new ClientboundSetBorderWarningDelayPacket(border), level.dimension());
            }
            
            @Override
            public void onSetWarningBlocks(final WorldBorder border, final int warningBlocks) {
                PlayerList.this.broadcastWorldborder(new ClientboundSetBorderWarningDistancePacket(border), level.dimension());
            }
            
            @Override
            public void onSetDamagePerBlock(final WorldBorder border, final double damagePerBlock) {
            }
            
            @Override
            public void onSetSafeZone(final WorldBorder border, final double safeZone) {
            }
        });
    }
    
    public Optional<CompoundTag> loadPlayerData(final NameAndId nameAndId) {
        final CompoundTag loadedPlayerTag = this.server.getWorldData().getLoadedPlayerTag();
        if (this.server.isSingleplayerOwner(nameAndId) && loadedPlayerTag != null) {
            PlayerList.LOGGER.debug("loading single player");
            return Optional.of(loadedPlayerTag);
        }
        return this.playerIo.load(nameAndId);
    }
    
    protected void save(final ServerPlayer player) {
        if (!player.getBukkitEntity().isPersistent()) {
            return;
        }
        player.lastSave = MinecraftServer.currentTick;
        this.playerIo.save(player);
        final ServerStatsCounter serverStatsCounter = player.getStats();
        if (serverStatsCounter != null) {
            serverStatsCounter.save();
        }
        final PlayerAdvancements playerAdvancements = player.getAdvancements();
        if (playerAdvancements != null) {
            playerAdvancements.save();
        }
    }
    
    public net.kyori.adventure.text.Component remove(final ServerPlayer player) {
        return this.remove(player, net.kyori.adventure.text.Component.translatable("multiplayer.player.left", NamedTextColor.YELLOW, GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? player.getBukkitEntity().displayName() : PaperAdventure.asAdventure(player.getDisplayName())));
    }
    
    public net.kyori.adventure.text.Component remove(final ServerPlayer player, final net.kyori.adventure.text.Component leaveMessage) {
        BossBarTask.removeFromAll(player.getBukkitEntity());
        final ServerLevel serverLevel = player.level();
        player.awardStat(Stats.LEAVE_GAME);
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer(InventoryCloseEvent.Reason.DISCONNECT);
        }
        final PlayerQuitEvent playerQuitEvent = new PlayerQuitEvent(player.getBukkitEntity(), leaveMessage, player.quitReason);
        this.cserver.getPluginManager().callEvent(playerQuitEvent);
        player.getBukkitEntity().disconnect();
        if (this.server.isSameThread()) {
            player.doTick();
        }
        if (this.collideRuleTeamName != null) {
            final Scoreboard scoreBoard = this.server.getLevel(Level.OVERWORLD).getScoreboard();
            final PlayerTeam team = scoreBoard.getPlayersTeam(this.collideRuleTeamName);
            if (player.getTeam() == team && team != null) {
                scoreBoard.removePlayerFromTeam(player.getScoreboardName(), team);
            }
        }
        if (!player.containerMenu.getCarried().isEmpty()) {
            final ItemStack carried = player.containerMenu.getCarried();
            player.containerMenu.setCarried(ItemStack.EMPTY);
            player.drop(carried, false);
        }
        this.save(player);
        if (player.isPassenger()) {
            final Entity rootVehicle = player.getRootVehicle();
            if (rootVehicle.hasExactlyOnePlayerPassenger()) {
                PlayerList.LOGGER.debug("Removing player mount");
                player.stopRiding();
                rootVehicle.getPassengersAndSelf().forEach(entity -> {
                    if (entity instanceof final AbstractVillager villager) {
                        final net.minecraft.world.entity.player.Player human = villager.getTradingPlayer();
                        if (human != null) {
                            villager.setTradingPlayer(null);
                        }
                    }
                    entity.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, EntityRemoveEvent.Cause.PLAYER_QUIT);
                    return;
                });
            }
        }
        player.unRide();
        for (final ThrownEnderpearl thrownEnderpearl : player.getEnderPearls()) {
            if (!thrownEnderpearl.level().paperConfig().misc.legacyEnderPearlBehavior) {
                thrownEnderpearl.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER, EntityRemoveEvent.Cause.PLAYER_QUIT);
            }
        }
        serverLevel.removePlayerImmediately(player, Entity.RemovalReason.UNLOADED_WITH_PLAYER);
        player.retireScheduler();
        player.getAdvancements().stopListening();
        this.players.remove(player);
        this.playersByName.remove(player.getScoreboardName().toLowerCase(Locale.ROOT));
        this.server.getCustomBossEvents().onPlayerDisconnect(player);
        final UUID uuid = player.getUUID();
        final ServerPlayer serverPlayer = this.playersByUUID.get(uuid);
        if (serverPlayer == player) {
            this.playersByUUID.remove(uuid);
            this.server.notificationManager().playerLeft(player);
        }
        final ClientboundPlayerInfoRemovePacket packet = new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID()));
        for (int i = 0; i < this.players.size(); ++i) {
            final ServerPlayer otherPlayer = this.players.get(i);
            if (otherPlayer.getBukkitEntity().canSee(player.getBukkitEntity())) {
                otherPlayer.connection.send(packet);
            }
            else {
                otherPlayer.getBukkitEntity().onEntityRemove(player);
            }
        }
        this.cserver.getScoreboardManager().removePlayer(player.getBukkitEntity());
        return playerQuitEvent.quitMessage();
    }
    
    public LoginResult canPlayerLogin(final SocketAddress socketAddress, final NameAndId nameAndId) {
        final UserBanListEntry userBanListEntry;
        if (this.bans.isBanned(nameAndId) && (userBanListEntry = this.bans.get(nameAndId)) != null) {
            final MutableComponent mutableComponent = Component.translatable("multiplayer.disconnect.banned.reason", userBanListEntry.getReasonMessage());
            if (userBanListEntry.getExpires() != null) {
                mutableComponent.append(Component.translatable("multiplayer.disconnect.banned.expiration", PlayerList.BAN_DATE_FORMAT.format(userBanListEntry.getExpires())));
            }
            return new LoginResult(mutableComponent, PlayerLoginEvent.Result.KICK_BANNED);
        }
        final LoginResult whitelistEventResult;
        if ((whitelistEventResult = this.isWhiteListedLogin(nameAndId)).result == PlayerLoginEvent.Result.KICK_WHITELIST) {
            return whitelistEventResult;
        }
        if (this.ipBans.isBanned(socketAddress)) {
            final IpBanListEntry ipBanListEntry = this.ipBans.get(socketAddress);
            final MutableComponent mutableComponent2 = Component.translatable("multiplayer.disconnect.banned_ip.reason", ipBanListEntry.getReasonMessage());
            if (ipBanListEntry.getExpires() != null) {
                mutableComponent2.append(Component.translatable("multiplayer.disconnect.banned_ip.expiration", PlayerList.BAN_DATE_FORMAT.format(ipBanListEntry.getExpires())));
            }
            return new LoginResult(mutableComponent2, PlayerLoginEvent.Result.KICK_BANNED);
        }
        return this.canBypassFullServerLogin(nameAndId, new LoginResult(Component.translatable("multiplayer.disconnect.server_full"), PlayerLoginEvent.Result.KICK_FULL));
    }
    
    public boolean disconnectAllPlayersWithProfile(final GameProfile profile) {
        final UUID profileId = profile.id();
        final Set<ServerPlayer> set = Sets.newIdentityHashSet();
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.getUUID().equals(profileId) || (GlobalConfiguration.get().proxies.isProxyOnlineMode() && serverPlayer.getGameProfile().name().equalsIgnoreCase(profile.name()))) {
                set.add(serverPlayer);
            }
        }
        final ServerPlayer serverPlayer2 = this.playersByUUID.get(profileId);
        if (serverPlayer2 != null) {
            set.add(serverPlayer2);
        }
        for (final ServerPlayer serverPlayer3 : set) {
            serverPlayer3.connection.disconnect(PlayerList.DUPLICATE_LOGIN_DISCONNECT_MESSAGE, DisconnectionReason.DUPLICATE_LOGIN_MESSAGE);
        }
        return !set.isEmpty();
    }
    
    public ServerPlayer respawn(final ServerPlayer player, final boolean keepInventory, final Entity.RemovalReason reason, final PlayerRespawnEvent.RespawnReason respawnReason) {
        if (UniverseConfig.enableParallelWorldTicking && !this.server.isSameThread()) {
            return this.server.submit(() -> this.respawn(player, keepInventory, reason, respawnReason)).join();
        }
        final ServerPlayer.RespawnResult result = player.findRespawnPositionAndUseSpawnBlock0(!keepInventory, TeleportTransition.DO_NOTHING, respawnReason);
        if (result == null) {
            return player;
        }
        final TeleportTransition teleportTransition = result.transition();
        final Level fromLevel = player.level();
        this.players.remove(player);
        this.playersByName.remove(player.getScoreboardName().toLowerCase(Locale.ROOT));
        player.level().removePlayerImmediately(player, reason);
        final ServerLevel level = teleportTransition.newLevel();
        final ServerPlayer serverPlayer = player;
        player.hasTickedAtLeastOnceInNewWorld = false;
        serverPlayer.connection = player.connection;
        serverPlayer.restoreFrom(player, keepInventory);
        serverPlayer.setId(player.getId());
        serverPlayer.setMainArm(player.getMainArm());
        for (final String string : player.getTags()) {
            serverPlayer.addTag(string);
        }
        if (!keepInventory) {
            player.reset();
        }
        serverPlayer.spawnIn(level);
        serverPlayer.unsetRemoved();
        serverPlayer.setShiftKeyDown(false);
        final Vec3 vec3 = teleportTransition.position();
        serverPlayer.snapTo(vec3.x, vec3.y, vec3.z, teleportTransition.yRot(), teleportTransition.xRot());
        serverPlayer.connection.resetPosition();
        level.getChunkSource().addTicketWithRadius(TicketType.POST_TELEPORT, new ChunkPos(Mth.floor(vec3.x()) >> 4, Mth.floor(vec3.z()) >> 4), 1);
        if (teleportTransition.missingRespawnBlock()) {
            serverPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0f));
            serverPlayer.setRespawnPosition(null, false, PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN);
        }
        final byte b = (byte)(keepInventory ? 1 : 0);
        final ServerLevel serverLevel = serverPlayer.level();
        final LevelData levelData = serverLevel.getLevelData();
        serverPlayer.connection.send(new ClientboundRespawnPacket(serverPlayer.createCommonSpawnInfo(serverLevel), b));
        serverPlayer.connection.internalTeleport(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
        serverPlayer.connection.send(new ClientboundSetDefaultSpawnPositionPacket(level.getRespawnData()));
        serverPlayer.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        serverPlayer.connection.send(new ClientboundSetExperiencePacket(serverPlayer.experienceProgress, serverPlayer.totalExperience, serverPlayer.experienceLevel));
        this.sendActivePlayerEffects(serverPlayer);
        this.sendLevelInfo(serverPlayer, level);
        this.sendPlayerPermissionLevel(serverPlayer);
        level.addRespawnedPlayer(serverPlayer);
        this.players.add(serverPlayer);
        this.playersByName.put(serverPlayer.getScoreboardName().toLowerCase(Locale.ROOT), serverPlayer);
        this.playersByUUID.put(serverPlayer.getUUID(), serverPlayer);
        serverPlayer.initInventoryMenu();
        serverPlayer.setHealth(serverPlayer.getHealth());
        this.sendAllPlayerInfo(player);
        player.onUpdateAbilities();
        final ServerPlayer.RespawnConfig respawnConfig = serverPlayer.getRespawnConfig();
        if (!keepInventory && respawnConfig != null) {
            final LevelData.RespawnData respawnData = respawnConfig.respawnData();
            final ServerLevel level2 = this.server.getLevel(respawnData.dimension());
            if (level2 != null) {
                final BlockPos blockPos = respawnData.pos();
                final BlockState blockState = level2.getBlockState(blockPos);
                if (blockState.is(Blocks.RESPAWN_ANCHOR)) {
                    serverPlayer.connection.send(new ClientboundSoundPacket(SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0f, 1.0f, level.getRandom().nextLong()));
                }
            }
        }
        if (serverPlayer.connection.isDisconnected()) {
            this.save(serverPlayer);
        }
        if (fromLevel != level) {
            new PlayerChangedWorldEvent(serverPlayer.getBukkitEntity(), fromLevel.getWorld()).callEvent();
            serverPlayer.triggerDimensionChangeTriggers(level);
        }
        new PlayerPostRespawnEvent(serverPlayer.getBukkitEntity(), CraftLocation.toBukkit(teleportTransition.position(), level, teleportTransition.yRot(), teleportTransition.xRot()), result.isBedSpawn(), result.isAnchorSpawn(), teleportTransition.missingRespawnBlock(), respawnReason).callEvent();
        return serverPlayer;
    }
    
    public void sendActivePlayerEffects(final ServerPlayer player) {
        this.sendActiveEffects(player, player.connection);
    }
    
    public void sendActiveEffects(final LivingEntity entity, final ServerGamePacketListenerImpl connection) {
        Objects.requireNonNull(connection);
        this.sendActiveEffects(entity, connection::send);
    }
    
    public void sendActiveEffects(final LivingEntity entity, final Consumer<Packet<? super ClientGamePacketListener>> packetConsumer) {
        for (final MobEffectInstance mobEffectInstance : entity.getActiveEffects()) {
            packetConsumer.accept(new ClientboundUpdateMobEffectPacket(entity.getId(), mobEffectInstance, false));
        }
    }
    
    public void sendPlayerPermissionLevel(final ServerPlayer player) {
        this.sendPlayerPermissionLevel(player, true);
    }
    
    public void sendPlayerPermissionLevel(final ServerPlayer player, final boolean recalculatePermissions) {
        final LevelBasedPermissionSet profilePermissions = this.server.getProfilePermissions(player.nameAndId());
        this.sendPlayerPermissionLevel(player, profilePermissions, recalculatePermissions);
    }
    
    public void tick() {
        if (++this.sendAllPlayerInfoIn > 600) {
            for (int i = 0; i < this.players.size(); ++i) {
                final ServerPlayer target = this.players.get(i);
                target.connection.send(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), Collections2.filter(this.players, t -> target.getBukkitEntity().canSee(t.getBukkitEntity()))));
            }
            this.sendAllPlayerInfoIn = 0;
        }
    }
    
    public void broadcastAll(final Packet packet, final net.minecraft.world.entity.player.Player entityhuman) {
        if (UniverseConfig.enableAsynchronousPacketSending) {
            Thread.ofVirtual().name("universe-packet-thread").start(() -> {
                this.players.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final ServerPlayer entityplayer2 = iterator2.next();
                    if (entityhuman != null && !entityplayer2.getBukkitEntity().canSee(entityhuman.getBukkitEntity())) {
                        continue;
                    }
                    else {
                        entityplayer2.connection.send(packet);
                    }
                }
            });
            return;
        }
        for (final ServerPlayer entityplayer : this.players) {
            if (entityhuman != null && !entityplayer.getBukkitEntity().canSee(entityhuman.getBukkitEntity())) {
                continue;
            }
            entityplayer.connection.send(packet);
        }
    }
    
    public void broadcastAll(final Packet packet, final Level world) {
        if (UniverseConfig.enableAsynchronousPacketSending) {
            Thread.ofVirtual().name("universe-packet-thread").start(() -> {
                for (int j = 0; j < world.players().size(); ++j) {
                    ((ServerPlayer)world.players().get(j)).connection.send(packet);
                }
            });
            return;
        }
        for (int i = 0; i < world.players().size(); ++i) {
            ((ServerPlayer)world.players().get(i)).connection.send(packet);
        }
    }
    
    public void broadcastAll(final Packet<?> packet) {
        if (UniverseConfig.enableAsynchronousPacketSending) {
            Thread.ofVirtual().name("universe-packet-thread").start(() -> {
                this.players.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final ServerPlayer serverPlayer2 = iterator2.next();
                    serverPlayer2.connection.send(packet);
                }
            });
            return;
        }
        for (final ServerPlayer serverPlayer : this.players) {
            serverPlayer.connection.send(packet);
        }
    }
    
    public void broadcastAll(final Packet<?> packet, final ResourceKey<Level> dimension) {
        if (UniverseConfig.enableAsynchronousPacketSending) {
            Thread.ofVirtual().name("universe-packet-thread").start(() -> {
                this.players.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final ServerPlayer serverPlayer2 = iterator2.next();
                    if (serverPlayer2.level().dimension() == dimension) {
                        serverPlayer2.connection.send(packet);
                    }
                }
            });
            return;
        }
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.level().dimension() == dimension) {
                serverPlayer.connection.send(packet);
            }
        }
    }
    
    public void broadcastSystemToTeam(final net.minecraft.world.entity.player.Player player, final Component message) {
        final Team team = player.getTeam();
        if (team != null) {
            for (final String string : team.getPlayers()) {
                final ServerPlayer playerByName = this.getPlayerByName(string);
                if (playerByName != null && playerByName != player) {
                    playerByName.sendSystemMessage(message);
                }
            }
        }
    }
    
    public void broadcastSystemToAllExceptTeam(final net.minecraft.world.entity.player.Player player, final Component message) {
        final Team team = player.getTeam();
        if (team == null) {
            this.broadcastSystemMessage(message, false);
        }
        else {
            for (int i = 0; i < this.players.size(); ++i) {
                final ServerPlayer serverPlayer = this.players.get(i);
                if (serverPlayer.getTeam() != team) {
                    serverPlayer.sendSystemMessage(message);
                }
            }
        }
    }
    
    public String[] getPlayerNamesArray() {
        final String[] strings = new String[this.players.size()];
        for (int i = 0; i < this.players.size(); ++i) {
            strings[i] = this.players.get(i).getGameProfile().name();
        }
        return strings;
    }
    
    public UserBanList getBans() {
        return this.bans;
    }
    
    public IpBanList getIpBans() {
        return this.ipBans;
    }
    
    public void op(final NameAndId nameAndId) {
        this.op(nameAndId, Optional.empty(), Optional.empty());
    }
    
    public void op(final NameAndId nameAndId, final Optional<LevelBasedPermissionSet> permissions, final Optional<Boolean> bypassesPlayerLimit) {
        this.ops.add(new ServerOpListEntry(nameAndId, permissions.orElse(this.server.operatorUserPermissions()), bypassesPlayerLimit.orElse(this.ops.canBypassPlayerLimit(nameAndId))));
        final ServerPlayer player = this.getPlayer(nameAndId.id());
        if (player != null) {
            this.sendPlayerPermissionLevel(player);
        }
    }
    
    public void deop(final NameAndId nameAndId) {
        if (this.ops.remove(nameAndId)) {
            final ServerPlayer player = this.getPlayer(nameAndId.id());
            if (player != null) {
                this.sendPlayerPermissionLevel(player);
            }
        }
    }
    
    private void sendPlayerPermissionLevel(final ServerPlayer player, final LevelBasedPermissionSet permissions) {
        this.sendPlayerPermissionLevel(player, permissions, true);
    }
    
    public void sendPlayerPermissionLevel(final ServerPlayer player, final LevelBasedPermissionSet permissions, final boolean recalculatePermissions) {
        if (player.connection != null) {
            final byte b = switch (permissions.level()) {
                default -> throw new MatchException(null, null);
                case ALL -> 24;
                case MODERATORS -> 25;
                case GAMEMASTERS -> 26;
                case ADMINS -> 27;
                case OWNERS -> 28;
            };
            player.connection.send(new ClientboundEntityEventPacket(player, b));
        }
        if (recalculatePermissions) {
            player.getBukkitEntity().recalculatePermissions();
            this.server.getCommands().sendCommands(player);
        }
        if (PurpurConfig.enderChestSixRows && PurpurConfig.enderChestPermissionRows) {
            final CraftHumanEntity bukkit = player.getBukkitEntity();
            if (bukkit.hasPermission("purpur.enderchest.rows.six")) {
                player.sixRowEnderchestSlotCount = 54;
            }
            else if (bukkit.hasPermission("purpur.enderchest.rows.five")) {
                player.sixRowEnderchestSlotCount = 45;
            }
            else if (bukkit.hasPermission("purpur.enderchest.rows.four")) {
                player.sixRowEnderchestSlotCount = 36;
            }
            else if (bukkit.hasPermission("purpur.enderchest.rows.three")) {
                player.sixRowEnderchestSlotCount = 27;
            }
            else if (bukkit.hasPermission("purpur.enderchest.rows.two")) {
                player.sixRowEnderchestSlotCount = 18;
            }
            else if (bukkit.hasPermission("purpur.enderchest.rows.one")) {
                player.sixRowEnderchestSlotCount = 9;
            }
        }
        else {
            player.sixRowEnderchestSlotCount = -1;
        }
    }
    
    public LoginResult canBypassFullServerLogin(final NameAndId nameAndId, final LoginResult currentResult) {
        final boolean shouldKick = this.players.size() >= this.getMaxPlayers() && !this.canBypassPlayerLimit(nameAndId);
        final PlayerServerFullCheckEvent fullCheckEvent = new PlayerServerFullCheckEvent(new CraftPlayerProfile(nameAndId), PaperAdventure.asAdventure(currentResult.message), shouldKick);
        fullCheckEvent.callEvent();
        if (fullCheckEvent.isAllowed()) {
            return LoginResult.ALLOW;
        }
        return new LoginResult(PaperAdventure.asVanilla(fullCheckEvent.kickMessage()), currentResult.result);
    }
    
    public LoginResult isWhiteListedLogin(final NameAndId nameAndId) {
        final boolean isOp = ((StoredUserList<NameAndId, V>)this.ops).contains(nameAndId);
        final boolean isWhitelisted = !this.isUsingWhitelist() || isOp || ((StoredUserList<NameAndId, V>)this.whitelist).contains(nameAndId);
        final net.kyori.adventure.text.Component configuredMessage = LegacyComponentSerializer.legacySection().deserialize(SpigotConfig.whitelistMessage);
        final ProfileWhitelistVerifyEvent event = new ProfileWhitelistVerifyEvent(new CraftPlayerProfile(nameAndId), this.isUsingWhitelist(), isWhitelisted, isOp, configuredMessage);
        event.callEvent();
        if (!event.isWhitelisted()) {
            return new LoginResult(PaperAdventure.asVanilla((event.kickMessage() == null) ? configuredMessage : event.kickMessage()), PlayerLoginEvent.Result.KICK_WHITELIST);
        }
        return LoginResult.ALLOW;
    }
    
    @DoNotUse
    public boolean isWhiteListed(final NameAndId nameAndId) {
        return !this.isUsingWhitelist() || ((StoredUserList<NameAndId, V>)this.ops).contains(nameAndId) || ((StoredUserList<NameAndId, V>)this.whitelist).contains(nameAndId);
    }
    
    public boolean isOp(final NameAndId nameAndId) {
        return ((StoredUserList<NameAndId, V>)this.ops).contains(nameAndId) || (this.server.isSingleplayerOwner(nameAndId) && this.server.getWorldData().isAllowCommands()) || this.allowCommandsForAllPlayers;
    }
    
    public ServerPlayer getPlayerByName(final String username) {
        return this.playersByName.get(username.toLowerCase(Locale.ROOT));
    }
    
    public void broadcast(final net.minecraft.world.entity.player.Player except, final double x, final double y, final double z, final double radius, final ResourceKey<Level> dimension, final Packet<?> packet) {
        if (UniverseConfig.enableAsynchronousPacketSending) {
            Thread.ofVirtual().name("universe-packet-thread").start(() -> {
                for (int j = 0; j < this.players.size(); ++j) {
                    final ServerPlayer serverPlayer2 = this.players.get(j);
                    if (except == null || serverPlayer2.getBukkitEntity().canSee(except.getBukkitEntity())) {
                        if (serverPlayer2 != except && serverPlayer2.level().dimension() == dimension) {
                            final double d4 = x - serverPlayer2.getX();
                            final double d5 = y - serverPlayer2.getY();
                            final double d6 = z - serverPlayer2.getZ();
                            if (d4 * d4 + d5 * d5 + d6 * d6 < radius * radius) {
                                serverPlayer2.connection.send(packet);
                            }
                        }
                    }
                }
            });
            return;
        }
        for (int i = 0; i < this.players.size(); ++i) {
            final ServerPlayer serverPlayer = this.players.get(i);
            if (except == null || serverPlayer.getBukkitEntity().canSee(except.getBukkitEntity())) {
                if (serverPlayer != except && serverPlayer.level().dimension() == dimension) {
                    final double d = x - serverPlayer.getX();
                    final double d2 = y - serverPlayer.getY();
                    final double d3 = z - serverPlayer.getZ();
                    if (d * d + d2 * d2 + d3 * d3 < radius * radius) {
                        serverPlayer.connection.send(packet);
                    }
                }
            }
        }
    }
    
    public void saveAll() {
        this.saveAll(-1);
    }
    
    public void saveAll(final int interval) {
        MCUtil.ensureMain("Save Players", () -> {
            int numSaved = 0;
            final long now = MinecraftServer.currentTick;
            for (int i = 0; i < this.players.size(); ++i) {
                final ServerPlayer player = this.players.get(i);
                if (interval == -1 || now - player.lastSave >= interval) {
                    this.save(player);
                    if (interval != -1 && ++numSaved >= GlobalConfiguration.get().playerAutoSave.maxPerTick()) {
                        break;
                    }
                }
            }
            return null;
        });
    }
    
    public UserWhiteList getWhiteList() {
        return this.whitelist;
    }
    
    public String[] getWhiteListNames() {
        return this.whitelist.getUserList();
    }
    
    public ServerOpList getOps() {
        return this.ops;
    }
    
    public String[] getOpNames() {
        return this.ops.getUserList();
    }
    
    public void reloadWhiteList() {
    }
    
    public void sendLevelInfo(final ServerPlayer player, final ServerLevel level) {
        final WorldBorder worldBorder = level.getWorldBorder();
        player.connection.send(new ClientboundInitializeBorderPacket(worldBorder));
        player.connection.send(new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), level.getGameRules().get(GameRules.ADVANCE_TIME)));
        player.connection.send(new ClientboundSetDefaultSpawnPositionPacket(level.getRespawnData()));
        if (level.isRaining()) {
            player.setPlayerWeather(WeatherType.DOWNFALL, false);
            player.updateWeather(-level.rainLevel, level.rainLevel, -level.thunderLevel, level.thunderLevel);
        }
        player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START, 0.0f));
        this.server.tickRateManager().updateJoiningPlayer(player);
    }
    
    public void sendAllPlayerInfo(final ServerPlayer player) {
        player.inventoryMenu.sendAllDataToRemote();
        final Collection<AttributeInstance> syncableAttributes = player.getAttributes().getSyncableAttributes();
        player.getBukkitEntity().injectScaledMaxHealth(syncableAttributes, true);
        player.connection.send(new ClientboundUpdateAttributesPacket(player.getId(), syncableAttributes));
        player.refreshEntityData(player);
        player.connection.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
        final int i = player.level().getGameRules().get(GameRules.REDUCED_DEBUG_INFO) ? 22 : 23;
        player.connection.send(new ClientboundEntityEventPacket(player, (byte)i));
        final float immediateRespawn = player.level().getGameRules().get(GameRules.IMMEDIATE_RESPAWN) ? 1.0f : 0.0f;
        player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, immediateRespawn));
    }
    
    public int getPlayerCount() {
        return this.players.size();
    }
    
    public int getMaxPlayers() {
        return this.server.getMaxPlayers();
    }
    
    public boolean isUsingWhitelist() {
        return this.server.isUsingWhitelist();
    }
    
    public List<ServerPlayer> getPlayersWithAddress(final String address) {
        final List<ServerPlayer> list = (List<ServerPlayer>)Lists.newArrayList();
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.getIpAddress().equals(address)) {
                list.add(serverPlayer);
            }
        }
        return list;
    }
    
    public int getViewDistance() {
        return this.viewDistance;
    }
    
    public int getSimulationDistance() {
        return this.simulationDistance;
    }
    
    public MinecraftServer getServer() {
        return this.server;
    }
    
    public CompoundTag getSingleplayerData() {
        return null;
    }
    
    public void setAllowCommandsForAllPlayers(final boolean allowCommandsForAllPlayers) {
        this.allowCommandsForAllPlayers = allowCommandsForAllPlayers;
    }
    
    public void removeAll() {
        this.removeAll(false);
    }
    
    public void removeAll(final boolean isRestarting) {
        for (final ServerPlayer player : this.players) {
            if (isRestarting) {
                player.connection.disconnect(LegacyComponentSerializer.legacySection().deserialize(SpigotConfig.restartMessage), PlayerKickEvent.Cause.UNKNOWN);
            }
            else {
                player.connection.disconnect(Objects.requireNonNullElseGet(this.server.server.shutdownMessage(), net.kyori.adventure.text.Component::empty));
            }
        }
        if (this.collideRuleTeamName != null) {
            final Scoreboard scoreboard = this.getServer().getLevel(Level.OVERWORLD).getScoreboard();
            final PlayerTeam team = scoreboard.getPlayersTeam(this.collideRuleTeamName);
            if (team != null) {
                scoreboard.removePlayerTeam(team);
            }
        }
    }
    
    public void broadcastSystemMessage(final Component message, final boolean overlay) {
        this.broadcastSystemMessage(message, serverPlayer -> message, overlay);
    }
    
    public void broadcastSystemMessage(final Component serverMessage, final Function<ServerPlayer, Component> playerMessageFactory, final boolean overlay) {
        this.server.sendSystemMessage(serverMessage);
        for (final ServerPlayer serverPlayer : this.players) {
            final Component component = playerMessageFactory.apply(serverPlayer);
            if (component != null) {
                serverPlayer.sendSystemMessage(component, overlay);
            }
        }
    }
    
    public void broadcastChatMessage(final PlayerChatMessage message, final CommandSourceStack sender, final ChatType.Bound boundChatType) {
        Objects.requireNonNull(sender);
        this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender.getPlayer(), boundChatType);
    }
    
    public void broadcastChatMessage(final PlayerChatMessage message, final ServerPlayer sender, final ChatType.Bound boundChatType) {
        this.broadcastChatMessage(message, sender, boundChatType, null);
    }
    
    public void broadcastChatMessage(final PlayerChatMessage message, final ServerPlayer sender, final ChatType.Bound boundChatType, final Function<Audience, Component> unsignedFunction) {
        Objects.requireNonNull(sender);
        this.broadcastChatMessage(message, sender::shouldFilterMessageTo, sender, boundChatType, unsignedFunction);
    }
    
    private void broadcastChatMessage(final PlayerChatMessage message, final Predicate<ServerPlayer> shouldFilterMessageTo, final ServerPlayer sender, final ChatType.Bound boundChatType) {
        this.broadcastChatMessage(message, shouldFilterMessageTo, sender, boundChatType, null);
    }
    
    public void broadcastChatMessage(final PlayerChatMessage message, final Predicate<ServerPlayer> shouldFilterMessageTo, final ServerPlayer sender, final ChatType.Bound boundChatType, final Function<Audience, Component> unsignedFunction) {
        final boolean flag = this.verifyChatTrusted(message);
        this.server.logChatMessage((unsignedFunction == null) ? message.decoratedContent() : unsignedFunction.apply(this.server.console), boundChatType, flag ? null : "Not Secure");
        final OutgoingChatMessage outgoingChatMessage = OutgoingChatMessage.create(message);
        boolean flag2 = false;
        final Packet<?> disguised = (sender != null && unsignedFunction == null) ? new ClientboundDisguisedChatPacket(outgoingChatMessage.content(), boundChatType) : null;
        for (final ServerPlayer serverPlayer : this.players) {
            final boolean flag3 = shouldFilterMessageTo.test(serverPlayer);
            if (sender != null && !serverPlayer.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                serverPlayer.connection.send((unsignedFunction != null) ? new ClientboundDisguisedChatPacket(unsignedFunction.apply(serverPlayer.getBukkitEntity()), boundChatType) : disguised);
            }
            else {
                serverPlayer.sendChatMessage(outgoingChatMessage, flag3, boundChatType, (unsignedFunction == null) ? null : unsignedFunction.apply(serverPlayer.getBukkitEntity()));
                flag2 |= (flag3 && message.isFullyFiltered());
            }
        }
        if (flag2 && sender != null) {
            sender.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
        }
    }
    
    public boolean verifyChatTrusted(final PlayerChatMessage message) {
        return UniverseConfig.disableChatReporting || (message.hasSignature() && !message.hasExpiredServer(Instant.now()));
    }
    
    public ServerStatsCounter getPlayerStats(final ServerPlayer player) {
        final GameProfile gameProfile = player.getGameProfile();
        final ServerStatsCounter playerStatsCounter = player.getStats();
        if (playerStatsCounter == null) {
            return this.getPlayerStats(gameProfile);
        }
        return playerStatsCounter;
    }
    
    public ServerStatsCounter getPlayerStats(final GameProfile gameProfile) {
        final Path path = this.locateStatsFile(gameProfile);
        return new ServerStatsCounter(this.server, path);
    }
    
    private Path locateStatsFile(final GameProfile profile) {
        final Path worldPath = this.server.getWorldPath(LevelResource.PLAYER_STATS_DIR);
        final Path path = worldPath.resolve(String.valueOf(profile.id()) + ".json");
        if (Files.exists(path, new LinkOption[0])) {
            return path;
        }
        final String string = profile.name() + ".json";
        if (FileUtil.isValidPathSegment(string)) {
            final Path path2 = worldPath.resolve(string);
            if (Files.isRegularFile(path2, new LinkOption[0])) {
                try {
                    return Files.move(path2, path, new CopyOption[0]);
                }
                catch (final IOException var7) {
                    PlayerList.LOGGER.warn("Failed to copy file {} to {}", string, path);
                    return path2;
                }
            }
        }
        return path;
    }
    
    public PlayerAdvancements getPlayerAdvancements(final ServerPlayer player) {
        final UUID uuid = player.getUUID();
        PlayerAdvancements playerAdvancements = player.getAdvancements();
        if (playerAdvancements == null) {
            final Path path = this.server.getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).resolve(String.valueOf(uuid) + ".json");
            playerAdvancements = new PlayerAdvancements(this.server.getFixerUpper(), this, this.server.getAdvancements(), path, player);
        }
        playerAdvancements.setPlayer(player);
        return playerAdvancements;
    }
    
    public void setViewDistance(final int viewDistance) {
        this.viewDistance = viewDistance;
        for (final ServerLevel serverLevel : this.server.levelsArray) {
            serverLevel.getChunkSource().setViewDistance(viewDistance);
        }
    }
    
    public void setSimulationDistance(final int simulationDistance) {
        this.simulationDistance = simulationDistance;
        for (final ServerLevel serverLevel : this.server.levelsArray) {
            serverLevel.getChunkSource().setSimulationDistance(simulationDistance);
        }
    }
    
    public List<ServerPlayer> getPlayers() {
        return this.players;
    }
    
    public ServerPlayer getPlayer(final UUID playerUUID) {
        return this.playersByUUID.get(playerUUID);
    }
    
    public ServerPlayer getPlayer(final String name) {
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.getGameProfile().name().equalsIgnoreCase(name)) {
                return serverPlayer;
            }
        }
        return null;
    }
    
    public boolean canBypassPlayerLimit(final NameAndId nameAndId) {
        return false;
    }
    
    public void reloadResources() {
        this.reloadAdvancementData();
        this.reloadTagData();
        this.reloadRecipes();
    }
    
    public void reloadAdvancementData() {
        for (final ServerPlayer player : this.players) {
            player.getAdvancements().reload(this.server.getAdvancements());
            player.getAdvancements().flushDirty(player, false);
        }
    }
    
    public void reloadTagData() {
        this.broadcastAll(new ClientboundUpdateTagsPacket(TagNetworkSerialization.serializeTagsToNetwork(this.registries)));
    }
    
    public void reloadRecipes() {
        final RecipeManager recipeManager = this.server.getRecipeManager();
        final ClientboundUpdateRecipesPacket clientboundUpdateRecipesPacket = new ClientboundUpdateRecipesPacket(recipeManager.getSynchronizedItemProperties(), recipeManager.getSynchronizedStonecutterRecipes());
        for (final ServerPlayer serverPlayer : this.players) {
            serverPlayer.connection.send(clientboundUpdateRecipesPacket);
            serverPlayer.getRecipeBook().sendInitialRecipeBook(serverPlayer);
        }
    }
    
    public boolean isAllowCommandsForAllPlayers() {
        return this.allowCommandsForAllPlayers;
    }
    
    public Map<String, ServerPlayer> getPlayersByName() {
        return this.playersByName;
    }
    
    static {
        USERBANLIST_FILE = new File("banned-players.json");
        IPBANLIST_FILE = new File("banned-ips.json");
        OPLIST_FILE = new File("ops.json");
        WHITELIST_FILE = new File("whitelist.json");
        CHAT_FILTERED_FULL = Component.translatable("chat.filtered_full");
        DUPLICATE_LOGIN_DISCONNECT_MESSAGE = Component.translatable("multiplayer.disconnect.duplicate_login");
        LOGGER = LogUtils.getLogger();
        BAN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z", Locale.ROOT);
    }
    
    record LoginResult(Component message, PlayerLoginEvent.Result result) {
        public static LoginResult ALLOW;
        
        public boolean isAllowed() {
            return this == LoginResult.ALLOW;
        }
        
        static {
            LoginResult.ALLOW = new LoginResult(null, PlayerLoginEvent.Result.ALLOWED);
        }
    }
}
