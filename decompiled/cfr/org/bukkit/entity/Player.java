/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.ClientOption;
import com.destroystokyo.paper.Title;
import com.destroystokyo.paper.network.NetworkClient;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.google.common.base.Preconditions;
import gg.hoplite.silvera.potion.RegenerationEffectProperties;
import gg.hoplite.silvera.profile.SilveraSkinProfile;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.entity.PlayerGiveResult;
import io.papermc.paper.math.Position;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBarViewer;
import net.kyori.adventure.identity.Identified;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackInfoLike;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.util.TriState;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.DyeColor;
import org.bukkit.Effect;
import org.bukkit.EntityEffect;
import org.bukkit.GameMode;
import org.bukkit.Input;
import org.bukkit.Instrument;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Note;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.ServerLinks;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.WeatherType;
import org.bukkit.WorldBorder;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.sign.Side;
import org.bukkit.conversations.Conversable;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapView;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Player
extends HumanEntity,
Conversable,
OfflinePlayer,
PluginMessageRecipient,
Identified,
BossBarViewer,
NetworkClient {
    @Override
    default public int getUniqueIdHash() {
        return this.getUniqueId().hashCode();
    }

    @Override
    default public Identity identity() {
        return Identity.identity(this.getUniqueId());
    }

    @Override
    public @UnmodifiableView Iterable<? extends BossBar> activeBossBars();

    public Component displayName();

    public void displayName(@Nullable Component var1);

    @Override
    public String getName();

    @Deprecated
    public String getDisplayName();

    @Deprecated
    public void setDisplayName(@Nullable String var1);

    public void playerListName(@Nullable Component var1);

    public Component playerListName();

    public @Nullable Component playerListHeader();

    public @Nullable Component playerListFooter();

    @Deprecated
    public String getPlayerListName();

    @Deprecated
    public void setPlayerListName(@Nullable String var1);

    public int getPlayerListOrder();

    public void setPlayerListOrder(int var1);

    @Deprecated
    public @Nullable String getPlayerListHeader();

    @Deprecated
    public @Nullable String getPlayerListFooter();

    @Deprecated
    public void setPlayerListHeader(@Nullable String var1);

    @Deprecated
    public void setPlayerListFooter(@Nullable String var1);

    @Deprecated
    public void setPlayerListHeaderFooter(@Nullable String var1, @Nullable String var2);

    public void setCompassTarget(Location var1);

    public Location getCompassTarget();

    @Override
    public @Nullable InetSocketAddress getAddress();

    public @Nullable InetSocketAddress getHAProxyAddress();

    public boolean isTransferred();

    public CompletableFuture<byte @Nullable []> retrieveCookie(NamespacedKey var1);

    public void storeCookie(NamespacedKey var1, byte[] var2);

    public void transfer(String var1, int var2);

    @Override
    public void sendRawMessage(String var1);

    @Deprecated
    public void kickPlayer(@Nullable String var1);

    default public void kick() {
        class Holder {
            public static final Component DEFAULT_KICK_MESSAGE = Component.translatable("multiplayer.disconnect.kicked");
            private static transient /* synthetic */ String GxYzPTJOnA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder(Player this$0) {
            }
        }
        this.kick(Holder.DEFAULT_KICK_MESSAGE);
    }

    default public void kick(@Nullable Component message) {
        this.kick(message, PlayerKickEvent.Cause.PLUGIN);
    }

    public void kick(@Nullable Component var1, PlayerKickEvent.Cause var2);

    public <E extends BanEntry<? super PlayerProfile>> @Nullable E ban(@Nullable String var1, @Nullable Date var2, @Nullable String var3, boolean var4);

    public <E extends BanEntry<? super PlayerProfile>> @Nullable E ban(@Nullable String var1, @Nullable Instant var2, @Nullable String var3, boolean var4);

    public <E extends BanEntry<? super PlayerProfile>> @Nullable E ban(@Nullable String var1, @Nullable Duration var2, @Nullable String var3, boolean var4);

    public @Nullable BanEntry<InetAddress> banIp(@Nullable String var1, @Nullable Date var2, @Nullable String var3, boolean var4);

    public @Nullable BanEntry<InetAddress> banIp(@Nullable String var1, @Nullable Instant var2, @Nullable String var3, boolean var4);

    public @Nullable BanEntry<InetAddress> banIp(@Nullable String var1, @Nullable Duration var2, @Nullable String var3, boolean var4);

    public void chat(String var1);

    public boolean performCommand(String var1);

    @Override
    @Deprecated(since="1.16.1")
    public boolean isOnGround();

    @Override
    public boolean isSneaking();

    @Override
    public void setSneaking(boolean var1);

    public boolean isSprinting();

    public void setSprinting(boolean var1);

    public void saveData();

    public void loadData();

    public void setSleepingIgnored(boolean var1);

    public boolean isSleepingIgnored();

    @Override
    default public @Nullable Location getRespawnLocation() {
        return this.getRespawnLocation(true);
    }

    @Deprecated(since="1.20.4")
    default public void setBedSpawnLocation(@Nullable Location location) {
        this.setBedSpawnLocation(location, false);
    }

    default public void setRespawnLocation(@Nullable Location location) {
        this.setRespawnLocation(location, false);
    }

    @Deprecated(since="1.20.4")
    default public void setBedSpawnLocation(@Nullable Location location, boolean force) {
        this.setRespawnLocation(location, force);
    }

    public void setRespawnLocation(@Nullable Location var1, boolean var2);

    @ApiStatus.Experimental
    public Collection<EnderPearl> getEnderPearls();

    public Input getCurrentInput();

    @Deprecated(since="1.6.2")
    default public void playNote(Location loc, byte instrument, byte note) {
        this.playNote(loc, Instrument.getByType(instrument), new Note(note));
    }

    public void playNote(Location var1, Instrument var2, Note var3);

    default public void playSound(Location location, Sound sound, float volume, float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }

    default public void playSound(Location location, String sound, float volume, float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }

    public void playSound(Location var1, Sound var2, SoundCategory var3, float var4, float var5);

    public void playSound(Location var1, String var2, SoundCategory var3, float var4, float var5);

    public void playSound(Location var1, Sound var2, SoundCategory var3, float var4, float var5, long var6);

    public void playSound(Location var1, String var2, SoundCategory var3, float var4, float var5, long var6);

    default public void playSound(Entity entity, Sound sound, float volume, float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }

    default public void playSound(Entity entity, String sound, float volume, float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }

    public void playSound(Entity var1, Sound var2, SoundCategory var3, float var4, float var5);

    public void playSound(Entity var1, String var2, SoundCategory var3, float var4, float var5);

    public void playSound(Entity var1, Sound var2, SoundCategory var3, float var4, float var5, long var6);

    public void playSound(Entity var1, String var2, SoundCategory var3, float var4, float var5, long var6);

    default public void stopSound(Sound sound) {
        this.stopSound(sound, null);
    }

    default public void stopSound(String sound) {
        this.stopSound(sound, null);
    }

    default public void stopSound(Sound sound, @Nullable SoundCategory category) {
        this.stopSound(sound.getKey().getKey(), category);
    }

    public void stopSound(String var1, @Nullable SoundCategory var2);

    public void stopSound(SoundCategory var1);

    public void stopAllSounds();

    @Deprecated(since="1.6.2")
    public void playEffect(Location var1, Effect var2, int var3);

    public <T> void playEffect(Location var1, Effect var2, @Nullable T var3);

    public boolean breakBlock(Block var1);

    @Deprecated(since="1.6.2")
    public void sendBlockChange(Location var1, Material var2, byte var3);

    public void sendBlockChange(Location var1, BlockData var2);

    public void sendBlockChanges(Collection<BlockState> var1);

    @Deprecated(since="1.20")
    default public void sendBlockChanges(Collection<BlockState> blocks, boolean suppressLightUpdates) {
        this.sendBlockChanges(blocks);
    }

    default public void sendBlockDamage(Location loc, float progress) {
        this.sendBlockDamage(loc, progress, this.getEntityId());
    }

    public void sendMultiBlockChange(Map<? extends Position, BlockData> var1);

    @Deprecated
    default public void sendMultiBlockChange(Map<? extends Position, BlockData> blockChanges, boolean suppressLightUpdates) {
        this.sendMultiBlockChange(blockChanges);
    }

    public void sendBlockDamage(Location var1, float var2, Entity var3);

    public void sendBlockDamage(Location var1, float var2, int var3);

    public void sendEquipmentChange(LivingEntity var1, EquipmentSlot var2, @Nullable ItemStack var3);

    public void sendEquipmentChange(LivingEntity var1, Map<EquipmentSlot, @Nullable ItemStack> var2);

    @Deprecated
    default public void sendSignChange(Location loc, @Nullable List<? extends Component> lines) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, DyeColor.BLACK);
    }

    @Deprecated
    default public void sendSignChange(Location loc, @Nullable List<? extends Component> lines, DyeColor dyeColor) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, dyeColor, false);
    }

    @Deprecated
    default public void sendSignChange(Location loc, @Nullable List<? extends Component> lines, boolean hasGlowingText) throws IllegalArgumentException {
        this.sendSignChange(loc, lines, DyeColor.BLACK, hasGlowingText);
    }

    @Deprecated
    public void sendSignChange(Location var1, @Nullable List<? extends Component> var2, DyeColor var3, boolean var4) throws IllegalArgumentException;

    @Deprecated
    public void sendSignChange(Location var1, @Nullable String @Nullable [] var2) throws IllegalArgumentException;

    @Deprecated
    public void sendSignChange(Location var1, @Nullable String @Nullable [] var2, DyeColor var3) throws IllegalArgumentException;

    @Deprecated
    public void sendSignChange(Location var1, @Nullable String @Nullable [] var2, DyeColor var3, boolean var4) throws IllegalArgumentException;

    public void sendBlockUpdate(Location var1, TileState var2) throws IllegalArgumentException;

    public void sendPotionEffectChange(LivingEntity var1, PotionEffect var2);

    public void sendPotionEffectChangeRemove(LivingEntity var1, PotionEffectType var2);

    public void sendMap(MapView var1);

    public void showWinScreen();

    public boolean hasSeenWinScreen();

    public void setHasSeenWinScreen(boolean var1);

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerFull(@Nullable String reason) {
        return this.banPlayerFull(reason, null, null);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerFull(@Nullable String reason, @Nullable String source) {
        return this.banPlayerFull(reason, null, source);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerFull(@Nullable String reason, @Nullable Date expires) {
        return this.banPlayerFull(reason, expires, null);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerFull(@Nullable String reason, @Nullable Date expires, @Nullable String source) {
        this.banPlayer(reason, expires, source);
        return this.banPlayerIP(reason, expires, source, true);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, boolean kickPlayer) {
        return this.banPlayerIP(reason, null, null, kickPlayer);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable String source, boolean kickPlayer) {
        return this.banPlayerIP(reason, null, source, kickPlayer);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable Date expires, boolean kickPlayer) {
        return this.banPlayerIP(reason, expires, null, kickPlayer);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason) {
        return this.banPlayerIP(reason, null, null);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable String source) {
        return this.banPlayerIP(reason, null, source);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable Date expires) {
        return this.banPlayerIP(reason, expires, null);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable Date expires, @Nullable String source) {
        return this.banPlayerIP(reason, expires, source, true);
    }

    @Deprecated(since="1.20.4")
    default public @Nullable BanEntry banPlayerIP(@Nullable String reason, @Nullable Date expires, @Nullable String source, boolean kickPlayer) {
        BanEntry<String> banEntry = Bukkit.getServer().getBanList(BanList.Type.IP).addBan((String)this.getAddress().getAddress().getHostAddress(), reason, expires, source);
        if (kickPlayer && this.isOnline()) {
            this.getPlayer().kickPlayer(reason);
        }
        return banEntry;
    }

    @Deprecated
    public void sendActionBar(String var1);

    @Deprecated
    public void sendActionBar(char var1, String var2);

    @Deprecated
    public void sendActionBar(BaseComponent ... var1);

    @Override
    @Deprecated
    default public void sendMessage(BaseComponent component) {
        this.spigot().sendMessage(component);
    }

    @Override
    @Deprecated
    default public void sendMessage(BaseComponent ... components) {
        this.spigot().sendMessage(components);
    }

    @Deprecated
    default public void sendMessage(ChatMessageType position, BaseComponent ... components) {
        this.spigot().sendMessage(position, components);
    }

    @Deprecated
    public void setPlayerListHeaderFooter(BaseComponent @Nullable [] var1, BaseComponent @Nullable [] var2);

    @Deprecated
    public void setPlayerListHeaderFooter(@Nullable BaseComponent var1, @Nullable BaseComponent var2);

    @Deprecated
    public void setTitleTimes(int var1, int var2, int var3);

    @Deprecated
    public void setSubtitle(BaseComponent[] var1);

    @Deprecated
    public void setSubtitle(BaseComponent var1);

    @Deprecated
    public void showTitle(@Nullable BaseComponent[] var1);

    @Deprecated
    public void showTitle(@Nullable BaseComponent var1);

    @Deprecated
    public void showTitle(@Nullable BaseComponent[] var1, @Nullable BaseComponent[] var2, int var3, int var4, int var5);

    @Deprecated
    public void showTitle(@Nullable BaseComponent var1, @Nullable BaseComponent var2, int var3, int var4, int var5);

    @Deprecated
    public void sendTitle(Title var1);

    @Deprecated
    public void updateTitle(Title var1);

    @Deprecated
    public void hideTitle();

    public void sendHurtAnimation(float var1);

    public void sendLinks(ServerLinks var1);

    public void addCustomChatCompletions(Collection<String> var1);

    public void removeCustomChatCompletions(Collection<String> var1);

    public void setCustomChatCompletions(Collection<String> var1);

    public void updateInventory();

    public @Nullable GameMode getPreviousGameMode();

    public void setPlayerTime(long var1, boolean var3);

    public long getPlayerTime();

    public long getPlayerTimeOffset();

    public boolean isPlayerTimeRelative();

    public void resetPlayerTime();

    public void setPlayerWeather(WeatherType var1);

    public @Nullable WeatherType getPlayerWeather();

    public void resetPlayerWeather();

    default public void giveExp(int amount) {
        this.giveExp(amount, false);
    }

    public int getExpCooldown();

    public void setExpCooldown(int var1);

    public void giveExp(int var1, boolean var2);

    public int applyMending(int var1);

    public void giveExpLevels(int var1);

    public float getExp();

    public void setExp(float var1);

    public int getLevel();

    public void setLevel(int var1);

    public int getTotalExperience();

    public void setTotalExperience(int var1);

    public @Range(from=0L, to=0x7FFFFFFFL) int calculateTotalExperiencePoints();

    public void setExperienceLevelAndProgress(@Range(from=0L, to=0x7FFFFFFFL) int var1);

    public int getExperiencePointsNeededForNextLevel();

    public void sendExperienceChange(float var1);

    public void sendExperienceChange(float var1, int var2);

    public boolean getAllowFlight();

    public void setAllowFlight(boolean var1);

    public void setFlyingFallDamage(TriState var1);

    public TriState hasFlyingFallDamage();

    @Deprecated(since="1.12.2")
    public void hidePlayer(Player var1);

    default public void hidePlayer(Plugin plugin, Player player) {
        this.hideEntity(plugin, player);
    }

    @Deprecated(since="1.12.2")
    public void showPlayer(Player var1);

    default public void showPlayer(Plugin plugin, Player player) {
        this.showEntity(plugin, player);
    }

    public boolean canSee(Player var1);

    public void hideEntity(Plugin var1, Entity var2);

    public void showEntity(Plugin var1, Entity var2);

    public boolean canSee(Entity var1);

    public boolean isListed(Player var1);

    public boolean unlistPlayer(Player var1);

    public boolean listPlayer(Player var1);

    public boolean isFlying();

    public void setFlying(boolean var1);

    public void setFlySpeed(float var1) throws IllegalArgumentException;

    public void setWalkSpeed(float var1) throws IllegalArgumentException;

    public float getFlySpeed();

    public float getWalkSpeed();

    @Deprecated(since="1.7.2")
    default public void setTexturePack(String url) {
        this.setResourcePack(url);
    }

    @Deprecated
    default public void setResourcePack(String url) {
        this.setResourcePack(url, (byte[])null);
    }

    @Deprecated
    default public void setResourcePack(String url, byte @Nullable [] hash) {
        this.setResourcePack(url, hash, false);
    }

    @Deprecated
    default public void setResourcePack(String url, byte @Nullable [] hash, @Nullable String prompt) {
        this.setResourcePack(url, hash, prompt, false);
    }

    default public void setResourcePack(String url, byte @Nullable [] hash, @Nullable Component prompt) {
        this.setResourcePack(url, hash, prompt, false);
    }

    @Deprecated
    default public void setResourcePack(String url, byte @Nullable [] hash, boolean force) {
        this.setResourcePack(url, hash, (String)null, force);
    }

    @Deprecated
    public void setResourcePack(String var1, byte @Nullable [] var2, @Nullable String var3, boolean var4);

    default public void setResourcePack(String url, byte @Nullable [] hash, @Nullable Component prompt, boolean force) {
        this.setResourcePack(UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)), url, hash, prompt, force);
    }

    @Deprecated
    public void setResourcePack(UUID var1, String var2, byte @Nullable [] var3, @Nullable String var4, boolean var5);

    public void setResourcePack(UUID var1, String var2, byte @Nullable [] var3, @Nullable Component var4, boolean var5);

    default public void setResourcePack(String url, String hash) {
        this.setResourcePack(url, hash, false);
    }

    default public void setResourcePack(String url, String hash, boolean required) {
        this.setResourcePack(url, hash, required, null);
    }

    default public void setResourcePack(String url, String hash, boolean required, @Nullable Component resourcePackPrompt) {
        this.setResourcePack(UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)), url, hash, resourcePackPrompt, required);
    }

    default public void setResourcePack(UUID uuid, String url, String hash, @Nullable Component resourcePackPrompt, boolean required) {
        this.sendResourcePacks(ResourcePackRequest.resourcePackRequest().required(required).replace(true).prompt(resourcePackPrompt).packs(ResourcePackInfo.resourcePackInfo(uuid, URI.create(url), hash), new ResourcePackInfoLike[0]));
    }

    public @Nullable PlayerResourcePackStatusEvent.Status getResourcePackStatus();

    @Deprecated(forRemoval=true, since="1.13.2")
    @Contract(value="-> null")
    default public @Nullable String getResourcePackHash() {
        return null;
    }

    default public boolean hasResourcePack() {
        return this.getResourcePackStatus() == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED;
    }

    public void addResourcePack(UUID var1, String var2, byte @Nullable [] var3, @Nullable String var4, boolean var5);

    public void removeResourcePack(UUID var1);

    public void removeResourcePacks();

    public Scoreboard getScoreboard();

    public void setScoreboard(Scoreboard var1) throws IllegalArgumentException, IllegalStateException;

    public @Nullable WorldBorder getWorldBorder();

    public void setWorldBorder(@Nullable WorldBorder var1);

    public void sendHealthUpdate(double var1, int var3, float var4);

    public void sendHealthUpdate();

    public boolean isHealthScaled();

    public void setHealthScaled(boolean var1);

    public void setHealthScale(double var1) throws IllegalArgumentException;

    public double getHealthScale();

    public @Nullable Entity getSpectatorTarget();

    public void setSpectatorTarget(@Nullable Entity var1);

    @Deprecated(since="1.8.7")
    public void sendTitle(@Nullable String var1, @Nullable String var2);

    @Deprecated
    public void sendTitle(@Nullable String var1, @Nullable String var2, int var3, int var4, int var5);

    @Override
    public void resetTitle();

    default public void spawnParticle(Particle particle, Location location, int count) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count);
    }

    default public void spawnParticle(Particle particle, double x, double y, double z, int count) {
        this.spawnParticle(particle, x, y, z, count, null);
    }

    default public <T> void spawnParticle(Particle particle, Location location, int count, @Nullable T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, data);
    }

    default public <T> void spawnParticle(Particle particle, double x, double y, double z, int count, @Nullable T data) {
        this.spawnParticle(particle, x, y, z, count, 0.0, 0.0, 0.0, data);
    }

    default public void spawnParticle(Particle particle, Location location, int count, double offsetX, double offsetY, double offsetZ) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ);
    }

    default public void spawnParticle(Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, null);
    }

    default public <T> void spawnParticle(Particle particle, Location location, int count, double offsetX, double offsetY, double offsetZ, @Nullable T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, data);
    }

    default public <T> void spawnParticle(Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, @Nullable T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, 1.0, data);
    }

    default public void spawnParticle(Particle particle, Location location, int count, double offsetX, double offsetY, double offsetZ, double extra) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra);
    }

    default public void spawnParticle(Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double extra) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, null);
    }

    default public <T> void spawnParticle(Particle particle, Location location, int count, double offsetX, double offsetY, double offsetZ, double extra, @Nullable T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data);
    }

    default public <T> void spawnParticle(Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double extra, @Nullable T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, false);
    }

    default public <T> void spawnParticle(Particle particle, Location location, int count, double offsetX, double offsetY, double offsetZ, double extra, @Nullable T data, boolean force) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data, force);
    }

    public <T> void spawnParticle(Particle var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15, @Nullable T var17, boolean var18);

    public AdvancementProgress getAdvancementProgress(Advancement var1);

    public int getClientViewDistance();

    public Locale locale();

    public int getPing();

    @Deprecated
    public String getLocale();

    public boolean getAffectsSpawning();

    public void setAffectsSpawning(boolean var1);

    public int getViewDistance();

    public void setViewDistance(int var1);

    public int getSimulationDistance();

    public void setSimulationDistance(int var1);

    @Deprecated
    default public int getNoTickViewDistance() {
        return this.getViewDistance();
    }

    @Deprecated
    default public void setNoTickViewDistance(int viewDistance) {
        this.setViewDistance(viewDistance);
    }

    public int getSendViewDistance();

    public void setSendViewDistance(int var1);

    public void updateCommands();

    public void openBook(ItemStack var1);

    @Override
    @Deprecated
    default public void openSign(Sign sign) {
        this.openSign(sign, Side.FRONT);
    }

    @Override
    public void openSign(Sign var1, Side var2);

    @ApiStatus.Experimental
    public void openVirtualSign(Position var1, Side var2);

    public void showDemoScreen();

    public boolean isAllowingServerListings();

    @Override
    default public HoverEvent<HoverEvent.ShowEntity> asHoverEvent(UnaryOperator<HoverEvent.ShowEntity> op) {
        return HoverEvent.showEntity((HoverEvent.ShowEntity)op.apply(HoverEvent.ShowEntity.of(this.getType().getKey(), this.getUniqueId(), this.displayName())));
    }

    @Override
    public PlayerProfile getPlayerProfile();

    public void setPlayerProfile(PlayerProfile var1);

    public float getCooldownPeriod();

    public float getCooledAttackStrength(float var1);

    public void resetCooldown();

    public <T> T getClientOption(ClientOption<T> var1);

    default public @Nullable Firework boostElytra(ItemStack firework) {
        Preconditions.checkState(this.isGliding(), "Player must be gliding");
        return this.fireworkBoost(firework);
    }

    public void sendOpLevel(byte var1);

    @Deprecated(since="1.20.1")
    public void addAdditionalChatCompletions(Collection<String> var1);

    @Deprecated(since="1.20.1")
    public void removeAdditionalChatCompletions(Collection<String> var1);

    public @Nullable String getClientBrandName();

    @Override
    public void setRotation(float var1, float var2);

    public void lookAt(Entity var1, LookAnchor var2, LookAnchor var3);

    default public void showElderGuardian() {
        this.showElderGuardian(false);
    }

    public void showElderGuardian(boolean var1);

    public int getWardenWarningCooldown();

    public void setWardenWarningCooldown(int var1);

    public int getWardenTimeSinceLastWarning();

    public void setWardenTimeSinceLastWarning(int var1);

    public int getWardenWarningLevel();

    public void setWardenWarningLevel(int var1);

    public void increaseWardenWarningLevel();

    public Duration getIdleDuration();

    public void resetIdleDuration();

    @ApiStatus.Experimental
    public @Unmodifiable Set<Long> getSentChunkKeys();

    @ApiStatus.Experimental
    public @Unmodifiable Set<Chunk> getSentChunks();

    default public boolean isChunkSent(Chunk chunk) {
        return this.isChunkSent(chunk.getChunkKey());
    }

    public boolean isChunkSent(long var1);

    @Override
    public Spigot spigot();

    public void sendEntityEffect(EntityEffect var1, Entity var2);

    default public PlayerGiveResult give(ItemStack ... items) {
        return this.give(List.of(items));
    }

    default public PlayerGiveResult give(Collection<ItemStack> items) {
        return this.give(items, true);
    }

    public PlayerGiveResult give(Collection<ItemStack> var1, boolean var2);

    public int getDeathScreenScore();

    public void setDeathScreenScore(int var1);

    @ApiStatus.Experimental
    public PlayerGameConnection getConnection();

    default public boolean disguise(@NonNull String username, @NonNull String descriptor, @NonNull String texture, @NonNull String signature, @Nullable String rank) {
        return this.disguise(new SilveraSkinProfile(username, descriptor, texture, signature, rank));
    }

    public boolean disguise(SilveraSkinProfile var1);

    public SilveraSkinProfile undisguise();

    public SilveraSkinProfile getDisguise();

    public boolean isDisguised();

    public String getMojangName();

    public SilveraSkinProfile getMojangProfile();

    public boolean isDamageable();

    public boolean hasContainerOpen();

    public void setCanWalkOnSnow(boolean var1);

    public boolean canWalkOnSnow();

    public void setRegenProperties(RegenerationEffectProperties var1);

    public void setHopliteBot(boolean var1);

    public boolean isHopliteBot();

    public static class Spigot
    extends Entity.Spigot {
        private static transient /* synthetic */ String hRIGQMmhpn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public InetSocketAddress getRawAddress() {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        public void respawn() {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        public Set<Player> getHiddenPlayers() {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Override
        @Deprecated
        public void sendMessage(BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Override
        @Deprecated
        public void sendMessage(BaseComponent ... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(ChatMessageType position, BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(ChatMessageType position, BaseComponent ... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(ChatMessageType position, @Nullable UUID sender, BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(ChatMessageType position, @Nullable UUID sender, BaseComponent ... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public int getPing() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}

