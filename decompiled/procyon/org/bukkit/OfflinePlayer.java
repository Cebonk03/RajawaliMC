// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import com.destroystokyo.paper.profile.PlayerProfile;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import io.papermc.paper.persistence.PersistentDataViewHolder;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.permissions.ServerOperator;

@NullMarked
public interface OfflinePlayer extends ServerOperator, AnimalTamer, ConfigurationSerializable, PersistentDataViewHolder, PlayerHeadObjectContents.SkinSource
{
    boolean isOnline();
    
    boolean isConnected();
    
    String getName();
    
    UUID getUniqueId();
    
    default int getUniqueIdHash() {
        return this.getUniqueId().hashCode();
    }
    
    PlayerProfile getPlayerProfile();
    
    boolean isBanned();
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayer(final String reason) {
        return this.banPlayer(reason, null, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayer(final String reason, final String source) {
        return this.banPlayer(reason, null, source);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayer(final String reason, final Date expires) {
        return this.banPlayer(reason, expires, null);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayer(final String reason, final Date expires, final String source) {
        return this.banPlayer(reason, expires, source, true);
    }
    
    @Deprecated(since = "1.20.4")
    default BanEntry banPlayer(final String reason, final Date expires, final String source, final boolean kickIfOnline) {
        final BanEntry banEntry = Bukkit.getServer().getBanList(BanList.Type.NAME).addBan(this.getName(), reason, expires, source);
        if (kickIfOnline && this.isOnline()) {
            this.getPlayer().kickPlayer(reason);
        }
        return banEntry;
    }
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Date p1, final String p2);
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Instant p1, final String p2);
    
     <E extends BanEntry<? super PlayerProfile>> E ban(final String p0, final Duration p1, final String p2);
    
    boolean isWhitelisted();
    
    void setWhitelisted(final boolean p0);
    
    Player getPlayer();
    
    long getFirstPlayed();
    
    @Deprecated
    long getLastPlayed();
    
    boolean hasPlayedBefore();
    
    @Deprecated(since = "1.20.4")
    default Location getBedSpawnLocation() {
        return this.getRespawnLocation();
    }
    
    long getLastLogin();
    
    long getLastSeen();
    
    default Location getRespawnLocation() {
        return this.getRespawnLocation(false);
    }
    
    Location getRespawnLocation(final boolean p0);
    
    void incrementStatistic(final Statistic p0) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0) throws IllegalArgumentException;
    
    void incrementStatistic(final Statistic p0, final int p1) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0, final int p1) throws IllegalArgumentException;
    
    void setStatistic(final Statistic p0, final int p1) throws IllegalArgumentException;
    
    int getStatistic(final Statistic p0) throws IllegalArgumentException;
    
    void incrementStatistic(final Statistic p0, final Material p1) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0, final Material p1) throws IllegalArgumentException;
    
    int getStatistic(final Statistic p0, final Material p1) throws IllegalArgumentException;
    
    void incrementStatistic(final Statistic p0, final Material p1, final int p2) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0, final Material p1, final int p2) throws IllegalArgumentException;
    
    void setStatistic(final Statistic p0, final Material p1, final int p2) throws IllegalArgumentException;
    
    void incrementStatistic(final Statistic p0, final EntityType p1) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0, final EntityType p1) throws IllegalArgumentException;
    
    int getStatistic(final Statistic p0, final EntityType p1) throws IllegalArgumentException;
    
    void incrementStatistic(final Statistic p0, final EntityType p1, final int p2) throws IllegalArgumentException;
    
    void decrementStatistic(final Statistic p0, final EntityType p1, final int p2);
    
    void setStatistic(final Statistic p0, final EntityType p1, final int p2);
    
    Location getLastDeathLocation();
    
    Location getLocation();
    
    PersistentDataContainerView getPersistentDataContainer();
    
    default void applySkinToPlayerHeadContents(final PlayerHeadObjectContents.Builder builder) {
        builder.id(this.getUniqueId());
    }
}
