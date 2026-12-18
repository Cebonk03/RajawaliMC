// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.entity.EntityType;
import org.bukkit.Material;
import org.bukkit.Statistic;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.World;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.core.GlobalPos;
import org.bukkit.Location;
import net.minecraft.nbt.Tag;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.Optionull;
import io.papermc.paper.persistence.PaperPersistentDataContainerView;
import java.io.File;
import org.bukkit.Bukkit;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.players.UserWhiteListEntry;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.BanEntry;
import java.util.Date;
import org.bukkit.BanList;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.Server;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.entity.Player;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.server.players.NameAndId;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.OfflinePlayer;

@SerializableAs("Player")
public class CraftOfflinePlayer implements OfflinePlayer, ConfigurationSerializable
{
    private final NameAndId nameAndId;
    private final CraftServer server;
    private final PlayerDataStorage storage;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    private PersistentDataContainerView persistentDataContainerView;
    
    protected CraftOfflinePlayer(final CraftServer server, final NameAndId nameAndId) {
        this.server = server;
        this.nameAndId = nameAndId;
        this.storage = server.console.playerDataStorage;
    }
    
    @Override
    public boolean isOnline() {
        return this.getPlayer() != null;
    }
    
    @Override
    public boolean isConnected() {
        return false;
    }
    
    @Override
    public String getName() {
        final Player player = this.getPlayer();
        if (player != null) {
            return player.getName();
        }
        if (!this.nameAndId.name().isEmpty()) {
            return this.nameAndId.name();
        }
        final CompoundTag data = this.getBukkitData();
        if (data != null) {
            return data.getString("lastKnownName").orElse(null);
        }
        return null;
    }
    
    @Override
    public UUID getUniqueId() {
        return this.nameAndId.id();
    }
    
    @Override
    public int getUniqueIdHash() {
        return this.nameAndId.id().hashCode();
    }
    
    @Override
    public PlayerProfile getPlayerProfile() {
        return CraftPlayerProfile.asBukkitCopy(this.nameAndId.toUncompletedGameProfile());
    }
    
    public Server getServer() {
        return this.server;
    }
    
    @Override
    public boolean isOp() {
        return this.server.getHandle().isOp(this.nameAndId);
    }
    
    @Override
    public void setOp(final boolean value) {
        if (value == this.isOp()) {
            return;
        }
        if (value) {
            this.server.getHandle().op(this.nameAndId);
        }
        else {
            this.server.getHandle().deop(this.nameAndId);
        }
    }
    
    @Override
    public boolean isBanned() {
        return this.server.getBanList(BanList.Type.PROFILE).isBanned(this.getPlayerProfile());
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Date expires, final String source) {
        return this.server.getBanList(BanList.Type.PROFILE).addBan(this.getPlayerProfile(), reason, expires, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Instant expires, final String source) {
        return this.server.getBanList(BanList.Type.PROFILE).addBan(this.getPlayerProfile(), reason, expires, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> ban(final String reason, final Duration duration, final String source) {
        return this.server.getBanList(BanList.Type.PROFILE).addBan(this.getPlayerProfile(), reason, duration, source);
    }
    
    public void setBanned(final boolean value) {
        if (value) {
            this.server.getBanList(BanList.Type.PROFILE).addBan(this.getPlayerProfile(), (String)null, (Date)null, (String)null);
        }
        else {
            this.server.getBanList(BanList.Type.PROFILE).pardon(this.getPlayerProfile());
        }
    }
    
    @Override
    public boolean isWhitelisted() {
        return this.server.getHandle().getWhiteList().isWhiteListed(this.nameAndId);
    }
    
    @Override
    public void setWhitelisted(final boolean value) {
        if (value) {
            this.server.getHandle().getWhiteList().add(new UserWhiteListEntry(this.nameAndId));
        }
        else {
            this.server.getHandle().getWhiteList().remove(this.nameAndId);
        }
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("UUID", this.nameAndId.id().toString());
        return result;
    }
    
    public static OfflinePlayer deserialize(final Map<String, Object> args) {
        if (args.get("name") != null) {
            return Bukkit.getServer().getOfflinePlayer(args.get("name"));
        }
        return Bukkit.getServer().getOfflinePlayer(UUID.fromString(args.get("UUID")));
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "[UUID=" + String.valueOf(this.nameAndId.id());
    }
    
    @Override
    public Player getPlayer() {
        return this.server.getPlayer(this.getUniqueId());
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof final OfflinePlayer other) {
            return this.getUniqueId().equals(other.getUniqueId());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 97 * hash + this.getUniqueId().hashCode();
        return hash;
    }
    
    private CompoundTag getData() {
        return this.storage.load(this.nameAndId).orElse(null);
    }
    
    private CompoundTag getBukkitData() {
        CompoundTag result = this.getData();
        if (result != null) {
            result = result.getCompound("bukkit").orElse(null);
        }
        return result;
    }
    
    private File getDataFile() {
        return new File(this.storage.getPlayerDir(), String.valueOf(this.getUniqueId()) + ".dat");
    }
    
    @Override
    public long getFirstPlayed() {
        final Player player = this.getPlayer();
        if (player != null) {
            return player.getFirstPlayed();
        }
        final CompoundTag data = this.getBukkitData();
        if (data != null) {
            return data.getLong("firstPlayed").orElseGet(() -> {
                final File file = this.getDataFile();
                return file.lastModified();
            });
        }
        return 0L;
    }
    
    @Override
    public long getLastPlayed() {
        final Player player = this.getPlayer();
        if (player != null) {
            return player.getLastPlayed();
        }
        final CompoundTag data = this.getBukkitData();
        if (data != null) {
            return data.getLong("lastPlayed").orElseGet(() -> {
                final File file = this.getDataFile();
                return file.lastModified();
            });
        }
        return 0L;
    }
    
    @Override
    public boolean hasPlayedBefore() {
        return this.getData() != null;
    }
    
    @Override
    public long getLastLogin() {
        final Player player = this.getPlayer();
        if (player != null) {
            return player.getLastLogin();
        }
        final CompoundTag data = this.getPaperData();
        if (data != null) {
            return data.getLong("LastLogin").orElseGet(() -> {
                final File file = this.getDataFile();
                return file.lastModified();
            });
        }
        return 0L;
    }
    
    @Override
    public long getLastSeen() {
        final Player player = this.getPlayer();
        if (player != null) {
            return player.getLastSeen();
        }
        final CompoundTag data = this.getPaperData();
        if (data != null) {
            return data.getLong("LastSeen").orElseGet(() -> {
                final File file = this.getDataFile();
                return file.lastModified();
            });
        }
        return 0L;
    }
    
    private CompoundTag getPaperData() {
        CompoundTag result = this.getData();
        if (result != null) {
            result = result.getCompound("Paper").orElse(null);
        }
        return result;
    }
    
    @Override
    public PersistentDataContainerView getPersistentDataContainer() {
        if (this.persistentDataContainerView == null) {
            this.persistentDataContainerView = new PaperPersistentDataContainerView(CraftOfflinePlayer.DATA_TYPE_REGISTRY) {
                private CompoundTag getPersistentTag() {
                    return Optionull.map(CraftOfflinePlayer.this.getData(), data -> data.getCompound("BukkitValues").orElse(null));
                }
                
                @Override
                public CompoundTag toTagCompound() {
                    return Objects.requireNonNullElseGet(this.getPersistentTag(), CompoundTag::new);
                }
                
                @Override
                public Tag getTag(final String key) {
                    return Optionull.map(this.getPersistentTag(), tag -> tag.get(key));
                }
                
                @Override
                public int getSize() {
                    return this.getPersistentTag().size();
                }
            };
        }
        return this.persistentDataContainerView;
    }
    
    @Override
    public Location getLastDeathLocation() {
        final CompoundTag data = this.getData();
        if (data == null) {
            return null;
        }
        return data.read("LastDeathLocation", GlobalPos.CODEC).map((Function<? super GlobalPos, ? extends Location>)CraftLocation::fromGlobalPos).orElse(null);
    }
    
    @Override
    public Location getLocation() {
        final CompoundTag data = this.getData();
        if (data == null) {
            return null;
        }
        final Vec3 pos = data.read("Pos", Vec3.CODEC).orElse(null);
        final Vec2 rot = data.read("Rotation", Vec2.CODEC).orElse(null);
        if (pos != null && rot != null) {
            final Long msb = data.getLong("WorldUUIDMost").orElse(null);
            final Long lsb = data.getLong("WorldUUIDLeast").orElse(null);
            final World world = (msb != null && lsb != null) ? this.server.getWorld(new UUID(msb, lsb)) : null;
            return new Location(world, pos.x(), pos.y(), pos.z(), rot.x, rot.y);
        }
        return null;
    }
    
    @Override
    public Location getRespawnLocation(final boolean loadLocationAndValidate) {
        final CompoundTag data = this.getData();
        if (data == null) {
            return null;
        }
        final ServerPlayer.RespawnConfig respawnConfig = data.read("respawn", ServerPlayer.RespawnConfig.CODEC).orElse(null);
        if (respawnConfig == null) {
            return null;
        }
        final ServerLevel level = this.server.console.getLevel(respawnConfig.respawnData().dimension());
        if (level == null) {
            return null;
        }
        if (!loadLocationAndValidate) {
            return CraftLocation.toBukkit(respawnConfig.respawnData().pos(), level, respawnConfig.respawnData().yaw(), respawnConfig.respawnData().pitch());
        }
        return ServerPlayer.findRespawnAndUseSpawnBlock(level, respawnConfig, false).map(resolvedPos -> CraftLocation.toBukkit(resolvedPos.position(), level, resolvedPos.yaw(), resolvedPos.pitch())).orElse(null);
    }
    
    private ServerStatsCounter getStatisticManager() {
        return this.server.getHandle().getPlayerStats(this.nameAndId.toUncompletedGameProfile());
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, null);
            manager.save();
        }
    }
    
    @Override
    public int getStatistic(final Statistic statistic) {
        if (this.isOnline()) {
            return this.getPlayer().getStatistic(statistic);
        }
        return CraftStatistic.getStatistic(this.getStatisticManager(), statistic);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final int newValue) {
        if (this.isOnline()) {
            this.getPlayer().setStatistic(statistic, newValue);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.setStatistic(manager, statistic, newValue, null);
            manager.save();
        }
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final Material material) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic, material);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, material, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final Material material) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic, material);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, material, null);
            manager.save();
        }
    }
    
    @Override
    public int getStatistic(final Statistic statistic, final Material material) {
        if (this.isOnline()) {
            return this.getPlayer().getStatistic(statistic, material);
        }
        return CraftStatistic.getStatistic(this.getStatisticManager(), statistic, material);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final Material material, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic, material, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, material, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final Material material, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic, material, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, material, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final Material material, final int newValue) {
        if (this.isOnline()) {
            this.getPlayer().setStatistic(statistic, material, newValue);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.setStatistic(manager, statistic, material, newValue, null);
            manager.save();
        }
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic, entityType);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, entityType, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic, entityType);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, entityType, null);
            manager.save();
        }
    }
    
    @Override
    public int getStatistic(final Statistic statistic, final EntityType entityType) {
        if (this.isOnline()) {
            return this.getPlayer().getStatistic(statistic, entityType);
        }
        return CraftStatistic.getStatistic(this.getStatisticManager(), statistic, entityType);
    }
    
    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().incrementStatistic(statistic, entityType, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.incrementStatistic(manager, statistic, entityType, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType, final int amount) {
        if (this.isOnline()) {
            this.getPlayer().decrementStatistic(statistic, entityType, amount);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.decrementStatistic(manager, statistic, entityType, amount, null);
            manager.save();
        }
    }
    
    @Override
    public void setStatistic(final Statistic statistic, final EntityType entityType, final int newValue) {
        if (this.isOnline()) {
            this.getPlayer().setStatistic(statistic, entityType, newValue);
        }
        else {
            final ServerStatsCounter manager = this.getStatisticManager();
            CraftStatistic.setStatistic(manager, statistic, entityType, newValue, null);
            manager.save();
        }
    }
    
    static {
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
    }
}
