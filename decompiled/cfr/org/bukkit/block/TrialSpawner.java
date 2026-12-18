/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.Collection;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.spawner.TrialSpawnerConfiguration;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface TrialSpawner
extends TileState {
    public long getCooldownEnd();

    public void setCooldownEnd(long var1);

    public long getNextSpawnAttempt();

    public void setNextSpawnAttempt(long var1);

    public int getCooldownLength();

    public void setCooldownLength(int var1);

    public int getRequiredPlayerRange();

    public void setRequiredPlayerRange(int var1);

    public Collection<Player> getTrackedPlayers();

    public boolean isTrackingPlayer(Player var1);

    public void startTrackingPlayer(Player var1);

    public void stopTrackingPlayer(Player var1);

    public Collection<Entity> getTrackedEntities();

    public boolean isTrackingEntity(Entity var1);

    public void startTrackingEntity(Entity var1);

    public void stopTrackingEntity(Entity var1);

    public boolean isOminous();

    public void setOminous(boolean var1);

    @ApiStatus.Experimental
    public TrialSpawnerConfiguration getNormalConfiguration();

    @ApiStatus.Experimental
    public TrialSpawnerConfiguration getOminousConfiguration();
}

