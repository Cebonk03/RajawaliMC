// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.spawner.TrialSpawnerConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface TrialSpawner extends TileState
{
    long getCooldownEnd();
    
    void setCooldownEnd(final long p0);
    
    long getNextSpawnAttempt();
    
    void setNextSpawnAttempt(final long p0);
    
    int getCooldownLength();
    
    void setCooldownLength(final int p0);
    
    int getRequiredPlayerRange();
    
    void setRequiredPlayerRange(final int p0);
    
    Collection<Player> getTrackedPlayers();
    
    boolean isTrackingPlayer(final Player p0);
    
    void startTrackingPlayer(final Player p0);
    
    void stopTrackingPlayer(final Player p0);
    
    Collection<Entity> getTrackedEntities();
    
    boolean isTrackingEntity(final Entity p0);
    
    void startTrackingEntity(final Entity p0);
    
    void stopTrackingEntity(final Entity p0);
    
    boolean isOminous();
    
    void setOminous(final boolean p0);
    
    @ApiStatus.Experimental
    TrialSpawnerConfiguration getNormalConfiguration();
    
    @ApiStatus.Experimental
    TrialSpawnerConfiguration getOminousConfiguration();
}
