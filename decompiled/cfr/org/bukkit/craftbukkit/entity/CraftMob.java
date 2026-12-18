/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.PaperPathfinder;
import com.destroystokyo.paper.entity.Pathfinder;
import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperLeashable;
import java.util.Optional;
import net.kyori.adventure.util.TriState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.loot.LootTable;
import org.jetbrains.annotations.NotNull;

public abstract class CraftMob
extends CraftLivingEntity
implements org.bukkit.entity.Mob,
PaperLeashable {
    private final PaperPathfinder paperPathfinder;

    public CraftMob(CraftServer server, Mob entity) {
        super(server, entity);
        this.paperPathfinder = new PaperPathfinder(entity);
    }

    @Override
    public Mob getHandle() {
        return (Mob)this.entity;
    }

    @Override
    public void setHandle(net.minecraft.world.entity.Entity entity) {
        super.setHandle(entity);
        this.paperPathfinder.setHandle(this.getHandle());
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return this.getHandle().shouldDespawnInPeaceful();
    }

    @Override
    public void setDespawnInPeacefulOverride(TriState state) {
        Preconditions.checkArgument(state != null, "TriState cannot be null");
        this.getHandle().despawnInPeacefulOverride = state;
    }

    @Override
    public TriState getDespawnInPeacefulOverride() {
        return this.getHandle().despawnInPeacefulOverride;
    }

    @Override
    public Pathfinder getPathfinder() {
        return this.paperPathfinder;
    }

    @Override
    public void setTarget(LivingEntity target) {
        Preconditions.checkState(!this.getHandle().generation, "Cannot set target during world generation");
        Mob entity = this.getHandle();
        if (target == null) {
            entity.setTarget(null, null);
        } else if (target instanceof CraftLivingEntity) {
            entity.setTarget(((CraftLivingEntity)target).getHandle(), null);
        }
    }

    @Override
    public CraftLivingEntity getTarget() {
        if (this.getHandle().getTarget() == null) {
            return null;
        }
        return (CraftLivingEntity)this.getHandle().getTarget().getBukkitEntity();
    }

    @Override
    public void setAware(boolean aware) {
        this.getHandle().aware = aware;
    }

    @Override
    public boolean isAware() {
        return this.getHandle().aware;
    }

    @Override
    public Sound getAmbientSound() {
        SoundEvent sound = this.getHandle().getAmbientSound();
        return sound != null ? CraftSound.minecraftToBukkit(sound) : null;
    }

    @Override
    public void setLootTable(LootTable table) {
        this.getHandle().lootTable = Optional.ofNullable(CraftLootTable.bukkitToMinecraft(table));
    }

    @Override
    public LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getHandle().getLootTable().orElse(null));
    }

    @Override
    public void setSeed(long seed) {
        this.getHandle().lootTableSeed = seed;
    }

    @Override
    public long getSeed() {
        return this.getHandle().lootTableSeed;
    }

    @Override
    public boolean isInDaylight() {
        return this.getHandle().isSunBurnTick();
    }

    @Override
    public void lookAt(@NotNull Location location) {
        Preconditions.checkNotNull(location, "location cannot be null");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), "location in a different world");
        this.getHandle().getLookControl().setLookAt(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public void lookAt(@NotNull Location location, float headRotationSpeed, float maxHeadPitch) {
        Preconditions.checkNotNull(location, "location cannot be null");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), "location in a different world");
        this.getHandle().getLookControl().setLookAt(location.getX(), location.getY(), location.getZ(), headRotationSpeed, maxHeadPitch);
    }

    @Override
    public void lookAt(@NotNull Entity entity) {
        Preconditions.checkNotNull(entity, "entity cannot be null");
        Preconditions.checkArgument(entity.getWorld().equals(this.getWorld()), "entity in a different world");
        this.getHandle().getLookControl().setLookAt(((CraftEntity)entity).getHandle());
    }

    @Override
    public void lookAt(@NotNull Entity entity, float headRotationSpeed, float maxHeadPitch) {
        Preconditions.checkNotNull(entity, "entity cannot be null");
        Preconditions.checkArgument(entity.getWorld().equals(this.getWorld()), "entity in a different world");
        this.getHandle().getLookControl().setLookAt(((CraftEntity)entity).getHandle(), headRotationSpeed, maxHeadPitch);
    }

    @Override
    public void lookAt(double x, double y, double z) {
        this.getHandle().getLookControl().setLookAt(x, y, z);
    }

    @Override
    public void lookAt(double x, double y, double z, float headRotationSpeed, float maxHeadPitch) {
        this.getHandle().getLookControl().setLookAt(x, y, z, headRotationSpeed, maxHeadPitch);
    }

    @Override
    public int getHeadRotationSpeed() {
        return this.getHandle().getHeadRotSpeed();
    }

    @Override
    public int getMaxHeadPitch() {
        return this.getHandle().getMaxHeadXRot();
    }

    @Override
    public boolean isLeftHanded() {
        return this.getHandle().isLeftHanded();
    }

    @Override
    public void setLeftHanded(boolean leftHanded) {
        this.getHandle().setLeftHanded(leftHanded);
    }

    @Override
    public boolean isAggressive() {
        return this.getHandle().isAggressive();
    }

    @Override
    public void setAggressive(boolean aggressive) {
        this.getHandle().setAggressive(aggressive);
    }

    @Override
    public int getPossibleExperienceReward() {
        return this.getHandle().getExperienceReward((ServerLevel)this.getHandle().level(), null);
    }

    @Override
    public boolean isLeashed() {
        return PaperLeashable.super.isLeashed();
    }

    @Override
    public Entity getLeashHolder() throws IllegalStateException {
        return PaperLeashable.super.getLeashHolder();
    }

    @Override
    public boolean setLeashHolder(Entity holder) {
        return PaperLeashable.super.setLeashHolder(holder);
    }
}

