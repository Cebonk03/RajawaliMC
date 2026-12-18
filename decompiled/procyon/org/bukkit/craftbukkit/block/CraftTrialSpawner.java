// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import net.minecraft.core.Holder;
import org.bukkit.spawner.TrialSpawnerConfiguration;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import org.bukkit.entity.Entity;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import org.bukkit.Bukkit;
import java.util.UUID;
import com.google.common.collect.ImmutableSet;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.TrialSpawner;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;

public class CraftTrialSpawner extends CraftBlockEntityState<TrialSpawnerBlockEntity> implements TrialSpawner
{
    private final CraftTrialSpawnerConfiguration normalConfig;
    private final CraftTrialSpawnerConfiguration ominousConfig;
    
    public CraftTrialSpawner(final World world, final TrialSpawnerBlockEntity blockEntity) {
        super(world, blockEntity);
        this.normalConfig = new CraftTrialSpawnerConfiguration(blockEntity.getTrialSpawner().normalConfig(), this.getSnapshot());
        this.ominousConfig = new CraftTrialSpawnerConfiguration(blockEntity.getTrialSpawner().ominousConfig(), this.getSnapshot());
    }
    
    protected CraftTrialSpawner(final CraftTrialSpawner state, final Location location) {
        super(state, location);
        this.normalConfig = state.normalConfig;
        this.ominousConfig = state.ominousConfig;
    }
    
    @Override
    public long getCooldownEnd() {
        return this.getSnapshot().trialSpawner.getStateData().cooldownEndsAt;
    }
    
    @Override
    public void setCooldownEnd(final long ticks) {
        this.getSnapshot().trialSpawner.getStateData().cooldownEndsAt = ticks;
    }
    
    @Override
    public long getNextSpawnAttempt() {
        return this.getSnapshot().trialSpawner.getStateData().nextMobSpawnsAt;
    }
    
    @Override
    public void setNextSpawnAttempt(final long ticks) {
        this.getSnapshot().trialSpawner.getStateData().nextMobSpawnsAt = ticks;
    }
    
    @Override
    public int getCooldownLength() {
        return this.getSnapshot().trialSpawner.getTargetCooldownLength();
    }
    
    @Override
    public void setCooldownLength(final int ticks) {
        this.getSnapshot().trialSpawner.config = this.getSnapshot().trialSpawner.config.overrideTargetCooldownLength(ticks);
    }
    
    @Override
    public int getRequiredPlayerRange() {
        return this.getSnapshot().trialSpawner.getRequiredPlayerRange();
    }
    
    @Override
    public void setRequiredPlayerRange(final int requiredPlayerRange) {
        this.getSnapshot().trialSpawner.config = this.getSnapshot().trialSpawner.config.overrideRequiredPlayerRange(requiredPlayerRange);
    }
    
    @Override
    public Collection<Player> getTrackedPlayers() {
        final ImmutableSet.Builder<Player> players = ImmutableSet.builder();
        for (final UUID uuid : this.getTrialData().detectedPlayers) {
            final Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                players.add(player);
            }
        }
        return players.build();
    }
    
    @Override
    public boolean isTrackingPlayer(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        return this.getTrialData().detectedPlayers.contains(player.getUniqueId());
    }
    
    @Override
    public void startTrackingPlayer(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        this.getTrialData().detectedPlayers.add(player.getUniqueId());
    }
    
    @Override
    public void stopTrackingPlayer(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        this.getTrialData().detectedPlayers.remove(player.getUniqueId());
    }
    
    @Override
    public Collection<Entity> getTrackedEntities() {
        final ImmutableSet.Builder<Entity> entities = ImmutableSet.builder();
        for (final UUID uuid : this.getTrialData().currentMobs) {
            final Entity entity = Bukkit.getEntity(uuid);
            if (entity != null) {
                entities.add(entity);
            }
        }
        return entities.build();
    }
    
    @Override
    public boolean isTrackingEntity(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        return this.getTrialData().currentMobs.contains(entity.getUniqueId());
    }
    
    @Override
    public void startTrackingEntity(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.getTrialData().currentMobs.add(entity.getUniqueId());
    }
    
    @Override
    public void stopTrackingEntity(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.getTrialData().currentMobs.remove(entity.getUniqueId());
    }
    
    @Override
    public boolean isOminous() {
        return super.data.getValueOrElse(TrialSpawnerBlock.OMINOUS, false);
    }
    
    @Override
    public void setOminous(final boolean ominous) {
        if (!super.data.hasProperty(TrialSpawnerBlock.OMINOUS)) {
            return;
        }
        this.getSnapshot().trialSpawner.isOminous = ominous;
        if (ominous) {
            super.data = ((StateHolder<O, net.minecraft.world.level.block.state.BlockState>)super.data).setValue((Property<Comparable>)TrialSpawnerBlock.OMINOUS, true);
            return;
        }
        super.data = ((StateHolder<O, net.minecraft.world.level.block.state.BlockState>)super.data).setValue((Property<Comparable>)TrialSpawnerBlock.OMINOUS, false);
    }
    
    @Override
    public TrialSpawnerConfiguration getNormalConfiguration() {
        return this.normalConfig;
    }
    
    @Override
    public TrialSpawnerConfiguration getOminousConfiguration() {
        return this.ominousConfig;
    }
    
    @Override
    protected void applyTo(final TrialSpawnerBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        blockEntity.trialSpawner.config = blockEntity.trialSpawner.config.overrideConfigs(Holder.direct(this.normalConfig.toMinecraft()), Holder.direct(this.ominousConfig.toMinecraft()));
    }
    
    private TrialSpawnerStateData getTrialData() {
        return this.getSnapshot().getTrialSpawner().getStateData();
    }
    
    @Override
    public CraftTrialSpawner copy() {
        return new CraftTrialSpawner(this, null);
    }
    
    @Override
    public CraftTrialSpawner copy(final Location location) {
        return new CraftTrialSpawner(this, location);
    }
}
