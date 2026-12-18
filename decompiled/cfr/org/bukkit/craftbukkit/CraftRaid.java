/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.Raid;
import org.bukkit.boss.BossBar;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Raider;
import org.bukkit.persistence.PersistentDataContainer;

public final class CraftRaid
implements Raid {
    private final net.minecraft.world.entity.raid.Raid handle;
    private final Level level;
    private static transient /* synthetic */ String AhNiuFuBoj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftRaid(net.minecraft.world.entity.raid.Raid handle, Level level) {
        this.handle = handle;
        this.level = level;
    }

    @Override
    public boolean isStarted() {
        return this.handle.isStarted();
    }

    @Override
    public long getActiveTicks() {
        return this.handle.ticksActive;
    }

    @Override
    public int getBadOmenLevel() {
        return this.handle.raidOmenLevel;
    }

    @Override
    public void setBadOmenLevel(int badOmenLevel) {
        int max = this.handle.getMaxRaidOmenLevel();
        Preconditions.checkArgument(0 <= badOmenLevel && badOmenLevel <= max, "Bad Omen level must be between 0 and %s", max);
        this.handle.raidOmenLevel = badOmenLevel;
    }

    @Override
    public Location getLocation() {
        BlockPos pos = this.handle.getCenter();
        return CraftLocation.toBukkit((Vec3i)pos, this.level);
    }

    @Override
    public Raid.RaidStatus getStatus() {
        if (this.handle.isStopped()) {
            return Raid.RaidStatus.STOPPED;
        }
        if (this.handle.isVictory()) {
            return Raid.RaidStatus.VICTORY;
        }
        if (this.handle.isLoss()) {
            return Raid.RaidStatus.LOSS;
        }
        return Raid.RaidStatus.ONGOING;
    }

    @Override
    public int getSpawnedGroups() {
        return this.handle.getGroupsSpawned();
    }

    @Override
    public int getTotalGroups() {
        return this.handle.numGroups + (this.handle.raidOmenLevel > 1 ? 1 : 0);
    }

    @Override
    public int getTotalWaves() {
        return this.handle.numGroups;
    }

    @Override
    public void setTotalWaves(int waves) {
        Preconditions.checkArgument(waves > 0, "Total waves must be greater than 0");
        Preconditions.checkArgument(waves <= 7, "Total waves must not be greater than 7");
        Preconditions.checkArgument(waves >= this.getSpawnedGroups(), "Total waves must be greater than or equal to the current spawned groups (%s)", this.getSpawnedGroups());
        this.handle.numGroups = waves;
    }

    @Override
    public float getTotalHealth() {
        return this.handle.getHealthOfLivingRaiders();
    }

    @Override
    public Set<UUID> getHeroes() {
        return Collections.unmodifiableSet(this.handle.heroesOfTheVillage);
    }

    @Override
    public List<Raider> getRaiders() {
        return this.handle.getRaiders().stream().map(entityRaider -> (Raider)((Object)entityRaider.getBukkitEntity())).collect(ImmutableList.toImmutableList());
    }

    public net.minecraft.world.entity.raid.Raid getHandle() {
        return this.handle;
    }

    @Override
    public int getId() {
        return this.handle.idOrNegativeOne;
    }

    @Override
    public BossBar getBossBar() {
        return new CraftBossBar(this.handle.raidEvent);
    }

    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.handle.persistentDataContainer;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        CraftRaid craftRaid = (CraftRaid)o;
        return this.handle.equals(craftRaid.handle);
    }

    public int hashCode() {
        return this.handle.hashCode();
    }
}

