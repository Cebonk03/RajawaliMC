// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import org.bukkit.boss.BossBar;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import org.bukkit.entity.Raider;
import java.util.List;
import java.util.Collections;
import java.util.UUID;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.Level;
import org.bukkit.Raid;

public final class CraftRaid implements Raid
{
    private final net.minecraft.world.entity.raid.Raid handle;
    private final Level level;
    
    public CraftRaid(final net.minecraft.world.entity.raid.Raid handle, final Level level) {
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
    public void setBadOmenLevel(final int badOmenLevel) {
        final int max = this.handle.getMaxRaidOmenLevel();
        Preconditions.checkArgument(0 <= badOmenLevel && badOmenLevel <= max, "Bad Omen level must be between 0 and %s", max);
        this.handle.raidOmenLevel = badOmenLevel;
    }
    
    @Override
    public Location getLocation() {
        final BlockPos pos = this.handle.getCenter();
        return CraftLocation.toBukkit(pos, this.level);
    }
    
    @Override
    public RaidStatus getStatus() {
        if (this.handle.isStopped()) {
            return RaidStatus.STOPPED;
        }
        if (this.handle.isVictory()) {
            return RaidStatus.VICTORY;
        }
        if (this.handle.isLoss()) {
            return RaidStatus.LOSS;
        }
        return RaidStatus.ONGOING;
    }
    
    @Override
    public int getSpawnedGroups() {
        return this.handle.getGroupsSpawned();
    }
    
    @Override
    public int getTotalGroups() {
        return this.handle.numGroups + ((this.handle.raidOmenLevel > 1) ? 1 : 0);
    }
    
    @Override
    public int getTotalWaves() {
        return this.handle.numGroups;
    }
    
    @Override
    public void setTotalWaves(final int waves) {
        Preconditions.checkArgument(waves > 0, (Object)"Total waves must be greater than 0");
        Preconditions.checkArgument(waves <= 7, (Object)"Total waves must not be greater than 7");
        Preconditions.checkArgument(waves >= this.getSpawnedGroups(), "Total waves must be greater than or equal to the current spawned groups (%s)", this.getSpawnedGroups());
        this.handle.numGroups = waves;
    }
    
    @Override
    public float getTotalHealth() {
        return this.handle.getHealthOfLivingRaiders();
    }
    
    @Override
    public Set<UUID> getHeroes() {
        return Collections.unmodifiableSet((Set<? extends UUID>)this.handle.heroesOfTheVillage);
    }
    
    @Override
    public List<Raider> getRaiders() {
        return this.handle.getRaiders().stream().map(entityRaider -> (Raider)entityRaider.getBukkitEntity()).collect((Collector<? super Object, ?, List<Raider>>)ImmutableList.toImmutableList());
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
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final CraftRaid craftRaid = (CraftRaid)o;
        return this.handle.equals(craftRaid.handle);
    }
    
    @Override
    public int hashCode() {
        return this.handle.hashCode();
    }
}
