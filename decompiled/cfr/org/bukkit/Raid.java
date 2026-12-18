/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Raider;
import org.bukkit.persistence.PersistentDataHolder;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Raid
extends PersistentDataHolder {
    public boolean isStarted();

    public long getActiveTicks();

    public int getBadOmenLevel();

    public void setBadOmenLevel(int var1);

    public Location getLocation();

    public RaidStatus getStatus();

    public int getSpawnedGroups();

    public int getTotalGroups();

    public int getTotalWaves();

    public void setTotalWaves(int var1);

    public float getTotalHealth();

    public Set<UUID> getHeroes();

    public List<Raider> getRaiders();

    @Deprecated(forRemoval=true, since="1.21.5")
    public int getId();

    public BossBar getBossBar();

    public static enum RaidStatus {
        ONGOING,
        VICTORY,
        LOSS,
        STOPPED;

    }
}

