// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.boss.BossBar;
import org.bukkit.entity.Raider;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import org.jspecify.annotations.NullMarked;
import org.bukkit.persistence.PersistentDataHolder;

@NullMarked
public interface Raid extends PersistentDataHolder
{
    boolean isStarted();
    
    long getActiveTicks();
    
    int getBadOmenLevel();
    
    void setBadOmenLevel(final int p0);
    
    Location getLocation();
    
    RaidStatus getStatus();
    
    int getSpawnedGroups();
    
    int getTotalGroups();
    
    int getTotalWaves();
    
    void setTotalWaves(final int p0);
    
    float getTotalHealth();
    
    Set<UUID> getHeroes();
    
    List<Raider> getRaiders();
    
    @Deprecated(forRemoval = true, since = "1.21.5")
    int getId();
    
    BossBar getBossBar();
    
    public enum RaidStatus
    {
        ONGOING, 
        VICTORY, 
        LOSS, 
        STOPPED;
    }
}
