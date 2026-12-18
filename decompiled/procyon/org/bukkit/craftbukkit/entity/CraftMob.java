// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Leashable;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import org.bukkit.event.entity.EntityTargetEvent;
import com.destroystokyo.paper.entity.Pathfinder;
import com.google.common.base.Preconditions;
import net.kyori.adventure.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.PaperPathfinder;
import io.papermc.paper.entity.PaperLeashable;
import org.bukkit.entity.Mob;

public abstract class CraftMob extends CraftLivingEntity implements Mob, PaperLeashable
{
    private final PaperPathfinder paperPathfinder;
    
    public CraftMob(final CraftServer server, final net.minecraft.world.entity.Mob entity) {
        super(server, entity);
        this.paperPathfinder = new PaperPathfinder(entity);
    }
    
    @Override
    public net.minecraft.world.entity.Mob getHandle() {
        return (net.minecraft.world.entity.Mob)super.entity;
    }
    
    @Override
    public void setHandle(final net.minecraft.world.entity.Entity entity) {
        super.setHandle(entity);
        this.paperPathfinder.setHandle(this.getHandle());
    }
    
    @Override
    public boolean shouldDespawnInPeaceful() {
        return this.getHandle().shouldDespawnInPeaceful();
    }
    
    @Override
    public void setDespawnInPeacefulOverride(final TriState state) {
        Preconditions.checkArgument(state != null, (Object)"TriState cannot be null");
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
    public void setTarget(final LivingEntity target) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot set target during world generation");
        final net.minecraft.world.entity.Mob entity = this.getHandle();
        if (target == null) {
            entity.setTarget(null, null);
        }
        else if (target instanceof final CraftLivingEntity craftLivingEntity) {
            entity.setTarget(craftLivingEntity.getHandle(), null);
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
    public void setAware(final boolean aware) {
        this.getHandle().aware = aware;
    }
    
    @Override
    public boolean isAware() {
        return this.getHandle().aware;
    }
    
    @Override
    public Sound getAmbientSound() {
        final SoundEvent sound = this.getHandle().getAmbientSound();
        return (sound != null) ? CraftSound.minecraftToBukkit(sound) : null;
    }
    
    @Override
    public void setLootTable(final LootTable table) {
        this.getHandle().lootTable = Optional.ofNullable(CraftLootTable.bukkitToMinecraft(table));
    }
    
    @Override
    public LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getHandle().getLootTable().orElse(null));
    }
    
    @Override
    public void setSeed(final long seed) {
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
    public void lookAt(@NotNull final Location location) {
        Preconditions.checkNotNull(location, (Object)"location cannot be null");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), (Object)"location in a different world");
        this.getHandle().getLookControl().setLookAt(location.getX(), location.getY(), location.getZ());
    }
    
    @Override
    public void lookAt(@NotNull final Location location, final float headRotationSpeed, final float maxHeadPitch) {
        Preconditions.checkNotNull(location, (Object)"location cannot be null");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), (Object)"location in a different world");
        this.getHandle().getLookControl().setLookAt(location.getX(), location.getY(), location.getZ(), headRotationSpeed, maxHeadPitch);
    }
    
    @Override
    public void lookAt(@NotNull final Entity entity) {
        Preconditions.checkNotNull(entity, (Object)"entity cannot be null");
        Preconditions.checkArgument(entity.getWorld().equals(this.getWorld()), (Object)"entity in a different world");
        this.getHandle().getLookControl().setLookAt(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public void lookAt(@NotNull final Entity entity, final float headRotationSpeed, final float maxHeadPitch) {
        Preconditions.checkNotNull(entity, (Object)"entity cannot be null");
        Preconditions.checkArgument(entity.getWorld().equals(this.getWorld()), (Object)"entity in a different world");
        this.getHandle().getLookControl().setLookAt(((CraftEntity)entity).getHandle(), headRotationSpeed, maxHeadPitch);
    }
    
    @Override
    public void lookAt(final double x, final double y, final double z) {
        this.getHandle().getLookControl().setLookAt(x, y, z);
    }
    
    @Override
    public void lookAt(final double x, final double y, final double z, final float headRotationSpeed, final float maxHeadPitch) {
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
    public void setLeftHanded(final boolean leftHanded) {
        this.getHandle().setLeftHanded(leftHanded);
    }
    
    @Override
    public boolean isAggressive() {
        return this.getHandle().isAggressive();
    }
    
    @Override
    public void setAggressive(final boolean aggressive) {
        this.getHandle().setAggressive(aggressive);
    }
    
    @Override
    public int getPossibleExperienceReward() {
        return this.getHandle().getExperienceReward((ServerLevel)this.getHandle().level(), null);
    }
    
    @Override
    public boolean isLeashed() {
        return super.isLeashed();
    }
    
    @Override
    public Entity getLeashHolder() throws IllegalStateException {
        return super.getLeashHolder();
    }
    
    @Override
    public boolean setLeashHolder(final Entity holder) {
        return super.setLeashHolder(holder);
    }
}
