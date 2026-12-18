// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.command.CommandSender;
import gg.hoplite.silvera.potion.RegenerationEffectProperties;
import gg.hoplite.silvera.profile.SilveraSkinProfile;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.entity.PlayerGiveResult;
import org.bukkit.EntityEffect;
import org.bukkit.Chunk;
import java.util.Set;
import io.papermc.paper.entity.LookAnchor;
import com.google.common.base.Preconditions;
import com.destroystokyo.paper.ClientOption;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.HoverEvent;
import java.util.function.UnaryOperator;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import java.util.Locale;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.advancement.Advancement;
import org.bukkit.Particle;
import org.bukkit.WorldBorder;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.Contract;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import net.kyori.adventure.resource.ResourcePackRequestLike;
import net.kyori.adventure.resource.ResourcePackInfoLike;
import net.kyori.adventure.resource.ResourcePackInfo;
import java.net.URI;
import net.kyori.adventure.resource.ResourcePackRequest;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.bukkit.plugin.Plugin;
import net.kyori.adventure.util.TriState;
import org.bukkit.WeatherType;
import org.bukkit.GameMode;
import org.bukkit.ServerLinks;
import com.destroystokyo.paper.Title;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.map.MapView;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.block.TileState;
import org.bukkit.DyeColor;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import io.papermc.paper.math.Position;
import java.util.Map;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.Effect;
import org.bukkit.SoundCategory;
import org.bukkit.Sound;
import org.bukkit.Note;
import org.bukkit.Instrument;
import org.bukkit.Input;
import org.jetbrains.annotations.ApiStatus;
import java.util.Collection;
import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.BanEntry;
import java.util.Date;
import org.bukkit.event.player.PlayerKickEvent;
import java.util.concurrent.CompletableFuture;
import org.bukkit.NamespacedKey;
import java.net.InetSocketAddress;
import org.bukkit.Location;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.identity.Identity;
import org.jspecify.annotations.NullMarked;
import com.destroystokyo.paper.network.NetworkClient;
import net.kyori.adventure.bossbar.BossBarViewer;
import net.kyori.adventure.identity.Identified;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.OfflinePlayer;
import org.bukkit.conversations.Conversable;

@NullMarked
public interface Player extends HumanEntity, Conversable, OfflinePlayer, PluginMessageRecipient, Identified, BossBarViewer, NetworkClient
{
    default int getUniqueIdHash() {
        return this.getUniqueId().hashCode();
    }
    
    default Identity identity() {
        return Identity.identity(this.getUniqueId());
    }
    
    Iterable<? extends BossBar> activeBossBars();
    
    Component displayName();
    
    void displayName(final Component p0);
    
    String getName();
    
    @Deprecated
    String getDisplayName();
    
    @Deprecated
    void setDisplayName(final String p0);
    
    void playerListName(final Component p0);
    
    Component playerListName();
    
    Component playerListHeader();
    
    Component playerListFooter();
    
    @Deprecated
    String getPlayerListName();
    
    @Deprecated
    void setPlayerListName(final String p0);
    
    int getPlayerListOrder();
    
    void setPlayerListOrder(final int p0);
    
    @Deprecated
    String getPlayerListHeader();
    
    @Deprecated
    String getPlayerListFooter();
    
    @Deprecated
    void setPlayerListHeader(final String p0);
    
    @Deprecated
    void setPlayerListFooter(final String p0);
    
    @Deprecated
    void setPlayerListHeaderFooter(final String p0, final String p1);
    
    void setCompassTarget(final Location p0);
    
    Location getCompassTarget();
    
    InetSocketAddress getAddress();
    
    InetSocketAddress getHAProxyAddress();
    
    boolean isTransferred();
    
    CompletableFuture<byte[]> retrieveCookie(final NamespacedKey p0);
    
    void storeCookie(final NamespacedKey p0, final byte[] p1);
    
    void transfer(final String p0, final int p1);
    
    void sendRawMessage(final String p0);
    
    @Deprecated
    void kickPlayer(final String p0);
    
    default void kick() {
        class Holder
        {
            public static final Component DEFAULT_KICK_MESSAGE;
            
            Holder(final Player this$0) {
            }
            
            static {
                DEFAULT_KICK_MESSAGE = Component.translatable("multiplayer.disconnect.kicked");
            }
        }
        
        this.kick(Holder.DEFAULT_KICK_MESSAGE);
    }
    
    default void kick(final Component message) {
        this.kick(message, PlayerKickEvent.Cause.PLUGIN);
    }
    
    void kick(final Component p0, final PlayerKickEvent.Cause p1);
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Date p1, final String p2, final boolean p3);
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Instant p1, final String p2, final boolean p3);
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Duration p1, final String p2, final boolean p3);
    
    BanEntry<InetAddress> banIp(final String p0, final Date p1, final String p2, final boolean p3);
    
    BanEntry<InetAddress> banIp(final String p0, final Instant p1, final String p2, final boolean p3);
    
    BanEntry<InetAddress> banIp(final String p0, final Duration p1, final String p2, final boolean p3);
    
    void chat(final String p0);
    
    boolean performCommand(final String p0);
    
    @Deprecated(since = "1.16.1")
    boolean isOnGround();
    
    boolean isSneaking();
    
    void setSneaking(final boolean p0);
    
    boolean isSprinting();
    
    void setSprinting(final boolean p0);
    
    void saveData();
    
    void loadData();
    
    void setSleepingIgnored(final boolean p0);
    
    boolean isSleepingIgnored();
    
    default Location getRespawnLocation() {
        return this.getRespawnLocation(true);
    }
    
    @Deprecated(since = "1.20.4")
    default void setBedSpawnLocation(final Location location) {
        this.setBedSpawnLocation(location, false);
    }
    
    default void setRespawnLocation(final Location location) {
        this.setRespawnLocation(location, false);
    }
    
    @Deprecated(since = "1.20.4")
    default void setBedSpawnLocation(final Location location, final boolean force) {
        this.setRespawnLocation(location, force);
    }
    
    void setRespawnLocation(final Location p0, final boolean p1);
    
    @ApiStatus.Experimental
    Collection<EnderPearl> getEnderPearls();
    
    Input getCurrentInput();
    
    @Deprecated(since = "1.6.2")
    default void playNote(final Location loc, final byte instrument, final byte note) {
        this.playNote(loc, Instrument.getByType(instrument), new Note(note));
    }
    
    void playNote(final Location p0, final Instrument p1, final Note p2);
    
    default void playSound(final Location location, final Sound sound, final float volume, final float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    default void playSound(final Location location, final String sound, final float volume, final float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    void playSound(final Location p0, final Sound p1, final SoundCategory p2, final float p3, final float p4);
    
    void playSound(final Location p0, final String p1, final SoundCategory p2, final float p3, final float p4);
    
    void playSound(final Location p0, final Sound p1, final SoundCategory p2, final float p3, final float p4, final long p5);
    
    void playSound(final Location p0, final String p1, final SoundCategory p2, final float p3, final float p4, final long p5);
    
    default void playSound(final Entity entity, final Sound sound, final float volume, final float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    default void playSound(final Entity entity, final String sound, final float volume, final float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    void playSound(final Entity p0, final Sound p1, final SoundCategory p2, final float p3, final float p4);
    
    void playSound(final Entity p0, final String p1, final SoundCategory p2, final float p3, final float p4);
    
    void playSound(final Entity p0, final Sound p1, final SoundCategory p2, final float p3, final float p4, final long p5);
    
    void playSound(final Entity p0, final String p1, final SoundCategory p2, final float p3, final float p4, final long p5);
    
    default void stopSound(final Sound sound) {
        this.stopSound(sound, null);
    }
    
    default void stopSound(final String sound) {
        this.stopSound(sound, null);
    }
    
    default void stopSound(final Sound sound, final SoundCategory category) {
        this.stopSound(sound.getKey().getKey(), category);
    }
    
    void stopSound(final String p0, final SoundCategory p1);
    
    void stopSound(final SoundCategory p0);
    
    void stopAllSounds();
    
    @Deprecated(since = "1.6.2")
    void playEffect(final Location p0, final Effect p1, final int p2);
    
     <T> void playEffect(final Location p0, final Effect p1, final T p2);
    
    boolean breakBlock(final Block p0);
    
    @Deprecated(since = "1.6.2")
    void sendBlockChange(final Location p0, final Material p1, final byte p2);
    
    void sendBlockChange(final Location p0, final BlockData p1);
    
    void sendBlockChanges(final Collection<BlockState> p0);
    
    @Deprecated(since = "1.20")
    default void sendBlockChanges(final Collection<BlockState> blocks, final boolean suppressLightUpdates) {
        this.sendBlockChanges(blocks);
    }
    
    default void sendBlockDamage(final Location loc, final float progress) {
        this.sendBlockDamage(loc, progress, this.getEntityId());
    }
    
    void sendMultiBlockChange(final Map<? extends Position, BlockData> p0);
    
    @Deprecated
    default void sendMultiBlockChange(final Map<? extends Position, BlockData> blockChanges, final boolean suppressLightUpdates) {
        this.sendMultiBlockChange(blockChanges);
    }
    
    void sendBlockDamage(final Location p0, final float p1, final Entity p2);
    
    void sendBlockDamage(final Location p0, final float p1, final int p2);
    
    void sendEquipmentChange(final LivingEntity p0, final EquipmentSlot p1, final ItemStack p2);
    
    void sendEquipmentChange(final LivingEntity p0, final Map<EquipmentSlot, ItemStack> p1);
    
    @Deprecated
    default void sendSignChange(final Location loc, final List<? extends Component> lines) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, DyeColor.BLACK);
    }
    
    @Deprecated
    default void sendSignChange(final Location loc, final List<? extends Component> lines, final DyeColor dyeColor) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, dyeColor, false);
    }
    
    @Deprecated
    default void sendSignChange(final Location loc, final List<? extends Component> lines, final boolean hasGlowingText) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, DyeColor.BLACK, hasGlowingText);
    }
    
    @Deprecated
    void sendSignChange(final Location p0, final List<? extends Component> p1, final DyeColor p2, final boolean p3) throws IllegalArgumentException;
    
    @Deprecated
    void sendSignChange(final Location p0, final String[] p1) throws IllegalArgumentException;
    
    @Deprecated
    void sendSignChange(final Location p0, final String[] p1, final DyeColor p2) throws IllegalArgumentException;
    
    @Deprecated
    void sendSignChange(final Location p0, final String[] p1, final DyeColor p2, final boolean p3) throws IllegalArgumentException;
    
    void sendBlockUpdate(final Location p0, final TileState p1) throws IllegalArgumentException;
    
    void sendPotionEffectChange(final LivingEntity p0, final PotionEffect p1);
    
    void sendPotionEffectChangeRemove(final LivingEntity p0, final PotionEffectType p1);
    
    void sendMap(final MapView p0);
    
    void showWinScreen();
    
    boolean hasSeenWinScreen();
    
    void setHasSeenWinScreen(final boolean p0);
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerFull(final String reason) {
        return this.banPlayerFull(reason, null, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerFull(final String reason, final String source) {
        return this.banPlayerFull(reason, null, source);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerFull(final String reason, final Date expires) {
        return this.banPlayerFull(reason, expires, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerFull(final String reason, final Date expires, final String source) {
        this.banPlayer(reason, expires, source);
        return this.banPlayerIP(reason, expires, source, true);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final boolean kickPlayer) {
        return this.banPlayerIP(reason, null, null, kickPlayer);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final String source, final boolean kickPlayer) {
        return this.banPlayerIP(reason, null, source, kickPlayer);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final Date expires, final boolean kickPlayer) {
        return this.banPlayerIP(reason, expires, null, kickPlayer);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason) {
        return this.banPlayerIP(reason, null, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final String source) {
        return this.banPlayerIP(reason, null, source);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final Date expires) {
        return this.banPlayerIP(reason, expires, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final Date expires, final String source) {
        return this.banPlayerIP(reason, expires, source, true);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayerIP(final String reason, final Date expires, final String source, final boolean kickPlayer) {
        final BanEntry banEntry = Bukkit.getServer().getBanList(BanList.Type.IP).addBan(this.getAddress().getAddress().getHostAddress(), reason, expires, source);
        if (kickPlayer && this.isOnline()) {
            this.getPlayer().kickPlayer(reason);
        }
        return banEntry;
    }
    
    @Deprecated
    void sendActionBar(final String p0);
    
    @Deprecated
    void sendActionBar(final char p0, final String p1);
    
    @Deprecated
    void sendActionBar(final BaseComponent... p0);
    
    @Deprecated
    default void sendMessage(final BaseComponent component) {
        this.spigot().sendMessage(component);
    }
    
    @Deprecated
    default void sendMessage(final BaseComponent... components) {
        this.spigot().sendMessage(components);
    }
    
    @Deprecated
    default void sendMessage(final ChatMessageType position, final BaseComponent... components) {
        this.spigot().sendMessage(position, components);
    }
    
    @Deprecated
    void setPlayerListHeaderFooter(final BaseComponent[] p0, final BaseComponent[] p1);
    
    @Deprecated
    void setPlayerListHeaderFooter(final BaseComponent p0, final BaseComponent p1);
    
    @Deprecated
    void setTitleTimes(final int p0, final int p1, final int p2);
    
    @Deprecated
    void setSubtitle(final BaseComponent[] p0);
    
    @Deprecated
    void setSubtitle(final BaseComponent p0);
    
    @Deprecated
    void showTitle(final BaseComponent[] p0);
    
    @Deprecated
    void showTitle(final BaseComponent p0);
    
    @Deprecated
    void showTitle(final BaseComponent[] p0, final BaseComponent[] p1, final int p2, final int p3, final int p4);
    
    @Deprecated
    void showTitle(final BaseComponent p0, final BaseComponent p1, final int p2, final int p3, final int p4);
    
    @Deprecated
    void sendTitle(final Title p0);
    
    @Deprecated
    void updateTitle(final Title p0);
    
    @Deprecated
    void hideTitle();
    
    void sendHurtAnimation(final float p0);
    
    void sendLinks(final ServerLinks p0);
    
    void addCustomChatCompletions(final Collection<String> p0);
    
    void removeCustomChatCompletions(final Collection<String> p0);
    
    void setCustomChatCompletions(final Collection<String> p0);
    
    void updateInventory();
    
    GameMode getPreviousGameMode();
    
    void setPlayerTime(final long p0, final boolean p1);
    
    long getPlayerTime();
    
    long getPlayerTimeOffset();
    
    boolean isPlayerTimeRelative();
    
    void resetPlayerTime();
    
    void setPlayerWeather(final WeatherType p0);
    
    WeatherType getPlayerWeather();
    
    void resetPlayerWeather();
    
    default void giveExp(final int amount) {
        this.giveExp(amount, false);
    }
    
    int getExpCooldown();
    
    void setExpCooldown(final int p0);
    
    void giveExp(final int p0, final boolean p1);
    
    int applyMending(final int p0);
    
    void giveExpLevels(final int p0);
    
    float getExp();
    
    void setExp(final float p0);
    
    int getLevel();
    
    void setLevel(final int p0);
    
    int getTotalExperience();
    
    void setTotalExperience(final int p0);
    
    int calculateTotalExperiencePoints();
    
    void setExperienceLevelAndProgress(final int p0);
    
    int getExperiencePointsNeededForNextLevel();
    
    void sendExperienceChange(final float p0);
    
    void sendExperienceChange(final float p0, final int p1);
    
    boolean getAllowFlight();
    
    void setAllowFlight(final boolean p0);
    
    void setFlyingFallDamage(final TriState p0);
    
    TriState hasFlyingFallDamage();
    
    @Deprecated(since = "1.12.2")
    void hidePlayer(final Player p0);
    
    default void hidePlayer(final Plugin plugin, final Player player) {
        this.hideEntity(plugin, player);
    }
    
    @Deprecated(since = "1.12.2")
    void showPlayer(final Player p0);
    
    default void showPlayer(final Plugin plugin, final Player player) {
        this.showEntity(plugin, player);
    }
    
    boolean canSee(final Player p0);
    
    void hideEntity(final Plugin p0, final Entity p1);
    
    void showEntity(final Plugin p0, final Entity p1);
    
    boolean canSee(final Entity p0);
    
    boolean isListed(final Player p0);
    
    boolean unlistPlayer(final Player p0);
    
    boolean listPlayer(final Player p0);
    
    boolean isFlying();
    
    void setFlying(final boolean p0);
    
    void setFlySpeed(final float p0) throws IllegalArgumentException;
    
    void setWalkSpeed(final float p0) throws IllegalArgumentException;
    
    float getFlySpeed();
    
    float getWalkSpeed();
    
    @Deprecated(since = "1.7.2")
    default void setTexturePack(final String url) {
        this.setResourcePack(url);
    }
    
    @Deprecated
    default void setResourcePack(final String url) {
        this.setResourcePack(url, (byte[])null);
    }
    
    @Deprecated
    default void setResourcePack(final String url, final byte[] hash) {
        this.setResourcePack(url, hash, false);
    }
    
    @Deprecated
    default void setResourcePack(final String url, final byte[] hash, final String prompt) {
        this.setResourcePack(url, hash, prompt, false);
    }
    
    default void setResourcePack(final String url, final byte[] hash, final Component prompt) {
        this.setResourcePack(url, hash, prompt, false);
    }
    
    @Deprecated
    default void setResourcePack(final String url, final byte[] hash, final boolean force) {
        this.setResourcePack(url, hash, (String)null, force);
    }
    
    @Deprecated
    void setResourcePack(final String p0, final byte[] p1, final String p2, final boolean p3);
    
    default void setResourcePack(final String url, final byte[] hash, final Component prompt, final boolean force) {
        this.setResourcePack(UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)), url, hash, prompt, force);
    }
    
    @Deprecated
    void setResourcePack(final UUID p0, final String p1, final byte[] p2, final String p3, final boolean p4);
    
    void setResourcePack(final UUID p0, final String p1, final byte[] p2, final Component p3, final boolean p4);
    
    default void setResourcePack(final String url, final String hash) {
        this.setResourcePack(url, hash, false);
    }
    
    default void setResourcePack(final String url, final String hash, final boolean required) {
        this.setResourcePack(url, hash, required, null);
    }
    
    default void setResourcePack(final String url, final String hash, final boolean required, final Component resourcePackPrompt) {
        this.setResourcePack(UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)), url, hash, resourcePackPrompt, required);
    }
    
    default void setResourcePack(final UUID uuid, final String url, final String hash, final Component resourcePackPrompt, final boolean required) {
        this.sendResourcePacks((ResourcePackRequestLike)ResourcePackRequest.resourcePackRequest().required(required).replace(true).prompt(resourcePackPrompt).packs((ResourcePackInfoLike)ResourcePackInfo.resourcePackInfo(uuid, URI.create(url), hash), new ResourcePackInfoLike[0]));
    }
    
    PlayerResourcePackStatusEvent.Status getResourcePackStatus();
    
    @Deprecated(forRemoval = true, since = "1.13.2")
    @Contract("-> null")
    default String getResourcePackHash() {
        return null;
    }
    
    default boolean hasResourcePack() {
        return this.getResourcePackStatus() == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED;
    }
    
    void addResourcePack(final UUID p0, final String p1, final byte[] p2, final String p3, final boolean p4);
    
    void removeResourcePack(final UUID p0);
    
    void removeResourcePacks();
    
    Scoreboard getScoreboard();
    
    void setScoreboard(final Scoreboard p0) throws IllegalArgumentException, IllegalStateException;
    
    WorldBorder getWorldBorder();
    
    void setWorldBorder(final WorldBorder p0);
    
    void sendHealthUpdate(final double p0, final int p1, final float p2);
    
    void sendHealthUpdate();
    
    boolean isHealthScaled();
    
    void setHealthScaled(final boolean p0);
    
    void setHealthScale(final double p0) throws IllegalArgumentException;
    
    double getHealthScale();
    
    Entity getSpectatorTarget();
    
    void setSpectatorTarget(final Entity p0);
    
    @Deprecated(since = "1.8.7")
    void sendTitle(final String p0, final String p1);
    
    @Deprecated
    void sendTitle(final String p0, final String p1, final int p2, final int p3, final int p4);
    
    void resetTitle();
    
    default void spawnParticle(final Particle particle, final Location location, final int count) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count);
    }
    
    default void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count) {
        this.spawnParticle(particle, x, y, z, count, (Object)null);
    }
    
    default <T> void spawnParticle(final Particle particle, final Location location, final int count, final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, data);
    }
    
    default <T> void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final T data) {
        this.spawnParticle(particle, x, y, z, count, 0.0, 0.0, 0.0, data);
    }
    
    default void spawnParticle(final Particle particle, final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ);
    }
    
    default void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, (Object)null);
    }
    
    default <T> void spawnParticle(final Particle particle, final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, data);
    }
    
    default <T> void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, 1.0, data);
    }
    
    default void spawnParticle(final Particle particle, final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra);
    }
    
    default void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, (Object)null);
    }
    
    default <T> void spawnParticle(final Particle particle, final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data);
    }
    
    default <T> void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, final T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, false);
    }
    
    default <T> void spawnParticle(final Particle particle, final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, final T data, final boolean force) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data, force);
    }
    
     <T> void spawnParticle(final Particle p0, final double p1, final double p2, final double p3, final int p4, final double p5, final double p6, final double p7, final double p8, final T p9, final boolean p10);
    
    AdvancementProgress getAdvancementProgress(final Advancement p0);
    
    int getClientViewDistance();
    
    Locale locale();
    
    int getPing();
    
    @Deprecated
    String getLocale();
    
    boolean getAffectsSpawning();
    
    void setAffectsSpawning(final boolean p0);
    
    int getViewDistance();
    
    void setViewDistance(final int p0);
    
    int getSimulationDistance();
    
    void setSimulationDistance(final int p0);
    
    @Deprecated
    default int getNoTickViewDistance() {
        return this.getViewDistance();
    }
    
    @Deprecated
    default void setNoTickViewDistance(final int viewDistance) {
        this.setViewDistance(viewDistance);
    }
    
    int getSendViewDistance();
    
    void setSendViewDistance(final int p0);
    
    void updateCommands();
    
    void openBook(final ItemStack p0);
    
    @Deprecated
    default void openSign(final Sign sign) {
        this.openSign(sign, Side.FRONT);
    }
    
    void openSign(final Sign p0, final Side p1);
    
    @ApiStatus.Experimental
    void openVirtualSign(final Position p0, final Side p1);
    
    void showDemoScreen();
    
    boolean isAllowingServerListings();
    
    default HoverEvent<HoverEvent.ShowEntity> asHoverEvent(final UnaryOperator<HoverEvent.ShowEntity> op) {
        return HoverEvent.showEntity(op.apply(HoverEvent.ShowEntity.of(this.getType().getKey(), this.getUniqueId(), this.displayName())));
    }
    
    PlayerProfile getPlayerProfile();
    
    void setPlayerProfile(final PlayerProfile p0);
    
    float getCooldownPeriod();
    
    float getCooledAttackStrength(final float p0);
    
    void resetCooldown();
    
     <T> T getClientOption(final ClientOption<T> p0);
    
    @Deprecated
    default Firework boostElytra(final ItemStack firework) {
        Preconditions.checkState(this.isGliding(), (Object)"Player must be gliding");
        return this.fireworkBoost(firework);
    }
    
    void sendOpLevel(final byte p0);
    
    @Deprecated(since = "1.20.1")
    void addAdditionalChatCompletions(final Collection<String> p0);
    
    @Deprecated(since = "1.20.1")
    void removeAdditionalChatCompletions(final Collection<String> p0);
    
    String getClientBrandName();
    
    void setRotation(final float p0, final float p1);
    
    void lookAt(final Entity p0, final LookAnchor p1, final LookAnchor p2);
    
    default void showElderGuardian() {
        this.showElderGuardian(false);
    }
    
    void showElderGuardian(final boolean p0);
    
    int getWardenWarningCooldown();
    
    void setWardenWarningCooldown(final int p0);
    
    int getWardenTimeSinceLastWarning();
    
    void setWardenTimeSinceLastWarning(final int p0);
    
    int getWardenWarningLevel();
    
    void setWardenWarningLevel(final int p0);
    
    void increaseWardenWarningLevel();
    
    Duration getIdleDuration();
    
    void resetIdleDuration();
    
    @ApiStatus.Experimental
    Set<Long> getSentChunkKeys();
    
    @ApiStatus.Experimental
    Set<Chunk> getSentChunks();
    
    default boolean isChunkSent(final Chunk chunk) {
        return this.isChunkSent(chunk.getChunkKey());
    }
    
    boolean isChunkSent(final long p0);
    
    Spigot spigot();
    
    void sendEntityEffect(final EntityEffect p0, final Entity p1);
    
    default PlayerGiveResult give(final ItemStack... items) {
        return this.give(List.of(items));
    }
    
    default PlayerGiveResult give(final Collection<ItemStack> items) {
        return this.give(items, true);
    }
    
    PlayerGiveResult give(final Collection<ItemStack> p0, final boolean p1);
    
    int getDeathScreenScore();
    
    void setDeathScreenScore(final int p0);
    
    @ApiStatus.Experimental
    PlayerGameConnection getConnection();
    
    default boolean disguise(final String username, final String descriptor, final String texture, final String signature, final String rank) {
        return this.disguise(new SilveraSkinProfile(username, descriptor, texture, signature, rank));
    }
    
    boolean disguise(final SilveraSkinProfile p0);
    
    SilveraSkinProfile undisguise();
    
    SilveraSkinProfile getDisguise();
    
    boolean isDisguised();
    
    String getMojangName();
    
    SilveraSkinProfile getMojangProfile();
    
    boolean isDamageable();
    
    boolean hasContainerOpen();
    
    void setCanWalkOnSnow(final boolean p0);
    
    boolean canWalkOnSnow();
    
    void setRegenProperties(final RegenerationEffectProperties p0);
    
    void setHopliteBot(final boolean p0);
    
    boolean isHopliteBot();
    
    public static class Spigot extends Entity.Spigot
    {
        public InetSocketAddress getRawAddress() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        public void respawn() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        public Set<Player> getHiddenPlayers() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        @Override
        public void sendMessage(final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        @Override
        public void sendMessage(final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(final ChatMessageType position, final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(final ChatMessageType position, final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(final ChatMessageType position, final UUID sender, final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(final ChatMessageType position, final UUID sender, final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public int getPing() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}
