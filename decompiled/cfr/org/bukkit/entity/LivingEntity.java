/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.block.TargetBlockInfo;
import com.destroystokyo.paper.entity.TargetEntityInfo;
import com.google.common.base.Preconditions;
import io.papermc.paper.entity.Frictional;
import io.papermc.paper.world.damagesource.CombatTracker;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attributable;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityCategory;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.RayTraceResult;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

public interface LivingEntity
extends Attributable,
Damageable,
ProjectileSource,
Frictional {
    public double getEyeHeight();

    public double getEyeHeight(boolean var1);

    @NotNull
    public Location getEyeLocation();

    @NotNull
    public List<Block> getLineOfSight(@Nullable Set<Material> var1, int var2);

    @NotNull
    public Block getTargetBlock(@Nullable Set<Material> var1, int var2);

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    default public Block getTargetBlock(int maxDistance) {
        return this.getTargetBlock(maxDistance, TargetBlockInfo.FluidMode.NEVER);
    }

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    public Block getTargetBlock(int var1, @NotNull TargetBlockInfo.FluidMode var2);

    @Nullable
    default public BlockFace getTargetBlockFace(int maxDistance) {
        return this.getTargetBlockFace(maxDistance, FluidCollisionMode.NEVER);
    }

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    public BlockFace getTargetBlockFace(int var1, @NotNull TargetBlockInfo.FluidMode var2);

    @Nullable
    public BlockFace getTargetBlockFace(int var1, @NotNull FluidCollisionMode var2);

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    default public TargetBlockInfo getTargetBlockInfo(int maxDistance) {
        return this.getTargetBlockInfo(maxDistance, TargetBlockInfo.FluidMode.NEVER);
    }

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    public TargetBlockInfo getTargetBlockInfo(int var1, @NotNull TargetBlockInfo.FluidMode var2);

    @Nullable
    default public Entity getTargetEntity(int maxDistance) {
        return this.getTargetEntity(maxDistance, false);
    }

    @Nullable
    public Entity getTargetEntity(int var1, boolean var2);

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    default public TargetEntityInfo getTargetEntityInfo(int maxDistance) {
        return this.getTargetEntityInfo(maxDistance, false);
    }

    @Nullable
    default public RayTraceResult rayTraceEntities(int maxDistance) {
        return this.rayTraceEntities(maxDistance, false);
    }

    @Deprecated(forRemoval=true, since="1.19.3")
    @Nullable
    public TargetEntityInfo getTargetEntityInfo(int var1, boolean var2);

    @Nullable
    public RayTraceResult rayTraceEntities(int var1, boolean var2);

    @NotNull
    public List<Block> getLastTwoTargetBlocks(@Nullable Set<Material> var1, int var2);

    @Nullable
    default public Block getTargetBlockExact(int maxDistance) {
        return this.getTargetBlockExact(maxDistance, FluidCollisionMode.NEVER);
    }

    @Nullable
    public Block getTargetBlockExact(int var1, @NotNull FluidCollisionMode var2);

    @Nullable
    default public RayTraceResult rayTraceBlocks(double maxDistance) {
        return this.rayTraceBlocks(maxDistance, FluidCollisionMode.NEVER);
    }

    @Nullable
    public RayTraceResult rayTraceBlocks(double var1, @NotNull FluidCollisionMode var3);

    public int getRemainingAir();

    public void setRemainingAir(int var1);

    public int getMaximumAir();

    public void setMaximumAir(int var1);

    @Deprecated(forRemoval=true, since="1.20.4")
    @Nullable
    public ItemStack getItemInUse();

    @Deprecated(forRemoval=true, since="1.20.4")
    public int getItemInUseTicks();

    @Deprecated(forRemoval=true, since="1.20.4")
    public void setItemInUseTicks(int var1);

    public @NonNegative int getArrowCooldown();

    public void setArrowCooldown(@NonNegative int var1);

    public @NonNegative int getArrowsInBody();

    default public void setArrowsInBody(@NonNegative int count) {
        this.setArrowsInBody(count, false);
    }

    public void setArrowsInBody(@NonNegative int var1, boolean var2);

    @Deprecated(since="1.21.10")
    default public void setNextArrowRemoval(@NonNegative int ticks) {
        this.setArrowCooldown(ticks);
    }

    @Deprecated(since="1.21.10")
    default public @NonNegative int getNextArrowRemoval() {
        return this.getArrowCooldown();
    }

    public @NonNegative int getBeeStingerCooldown();

    public void setBeeStingerCooldown(@NonNegative int var1);

    public @NonNegative int getBeeStingersInBody();

    public void setBeeStingersInBody(@NonNegative int var1);

    @Deprecated(since="1.21.10")
    default public void setNextBeeStingerRemoval(@NonNegative int ticks) {
        this.setBeeStingerCooldown(ticks);
    }

    @Deprecated(since="1.21.10")
    default public @NonNegative int getNextBeeStingerRemoval() {
        return this.getBeeStingerCooldown();
    }

    public int getMaximumNoDamageTicks();

    public void setMaximumNoDamageTicks(int var1);

    public double getLastDamage();

    public void setLastDamage(double var1);

    public int getNoDamageTicks();

    public void setNoDamageTicks(int var1);

    public int getNoActionTicks();

    public void setNoActionTicks(int var1);

    @Nullable
    public Player getKiller();

    public void setKiller(@Nullable Player var1);

    default public boolean addPotionEffect(@NotNull PotionEffect effect) {
        return this.addPotionEffect(effect, false);
    }

    @Deprecated(since="1.15.2")
    public boolean addPotionEffect(@NotNull PotionEffect var1, boolean var2);

    public boolean addPotionEffects(@NotNull Collection<PotionEffect> var1);

    public boolean hasPotionEffect(@NotNull PotionEffectType var1);

    @Nullable
    public PotionEffect getPotionEffect(@NotNull PotionEffectType var1);

    public void removePotionEffect(@NotNull PotionEffectType var1);

    @NotNull
    public Collection<PotionEffect> getActivePotionEffects();

    public boolean clearActivePotionEffects();

    public boolean hasLineOfSight(@NotNull Entity var1);

    public boolean hasLineOfSight(@NotNull Location var1);

    public boolean getRemoveWhenFarAway();

    public void setRemoveWhenFarAway(boolean var1);

    @Nullable
    public EntityEquipment getEquipment();

    public void setCanPickupItems(boolean var1);

    public boolean getCanPickupItems();

    public boolean isLeashed();

    @NotNull
    public Entity getLeashHolder() throws IllegalStateException;

    public boolean setLeashHolder(@Nullable Entity var1);

    public boolean isGliding();

    public void setGliding(boolean var1);

    public boolean isSwimming();

    @Deprecated
    public void setSwimming(boolean var1);

    public boolean isRiptiding();

    public void setRiptiding(boolean var1);

    public boolean isSleeping();

    public boolean isClimbing();

    public void setAI(boolean var1);

    public boolean hasAI();

    public void attack(@NotNull Entity var1);

    public void swingMainHand();

    public void swingOffHand();

    public void playHurtAnimation(float var1);

    public void setCollidable(boolean var1);

    public boolean isCollidable();

    @NotNull
    public Set<UUID> getCollidableExemptions();

    @Nullable
    public <T> T getMemory(@NotNull MemoryKey<T> var1);

    public <T> void setMemory(@NotNull MemoryKey<T> var1, @Nullable T var2);

    @Nullable
    public Sound getHurtSound();

    @Nullable
    public Sound getDeathSound();

    @NotNull
    public Sound getFallDamageSound(int var1);

    @NotNull
    public Sound getFallDamageSoundSmall();

    @NotNull
    public Sound getFallDamageSoundBig();

    @NotNull
    public Sound getDrinkingSound(@NotNull ItemStack var1);

    @NotNull
    public Sound getEatingSound(@NotNull ItemStack var1);

    public boolean canBreatheUnderwater();

    @Deprecated(since="1.20.5", forRemoval=true)
    @NotNull
    @Contract(value="-> fail")
    public EntityCategory getCategory();

    @Deprecated
    default public @NonNegative int getArrowsStuck() {
        return this.getArrowsInBody();
    }

    @Deprecated
    default public void setArrowsStuck(@NonNegative int arrows) {
        this.setArrowsInBody(arrows, true);
    }

    @Deprecated(since="1.21.9")
    default public int getShieldBlockingDelay() {
        return 5;
    }

    @Deprecated(since="1.21.9")
    default public void setShieldBlockingDelay(int delay) {
    }

    public float getSidewaysMovement();

    public float getUpwardsMovement();

    public float getForwardsMovement();

    @ApiStatus.Experimental
    public void startUsingItem(@NotNull EquipmentSlot var1);

    @ApiStatus.Experimental
    public void completeUsingActiveItem();

    public @NotNull ItemStack getActiveItem();

    public void clearActiveItem();

    public int getActiveItemRemainingTime();

    public void setActiveItemRemainingTime(@Range(from=0L, to=0x7FFFFFFFL) int var1);

    public boolean hasActiveItem();

    public int getActiveItemUsedTime();

    public @NotNull EquipmentSlot getActiveItemHand();

    @ApiStatus.Obsolete(since="1.20.4")
    default public int getItemUseRemainingTime() {
        return this.getActiveItemRemainingTime();
    }

    @ApiStatus.Obsolete(since="1.20.4")
    default public int getHandRaisedTime() {
        return this.getActiveItemUsedTime();
    }

    @ApiStatus.Obsolete(since="1.20.4")
    default public boolean isHandRaised() {
        return this.hasActiveItem();
    }

    @NotNull
    @ApiStatus.Obsolete(since="1.20.4")
    default public EquipmentSlot getHandRaised() {
        return this.getActiveItemHand();
    }

    public boolean isJumping();

    public void setJumping(boolean var1);

    default public void playPickupItemAnimation(@NotNull Item item) {
        this.playPickupItemAnimation(item, item.getItemStack().getAmount());
    }

    public void playPickupItemAnimation(@NotNull Item var1, int var2);

    public float getHurtDirection();

    @Deprecated
    public void setHurtDirection(float var1);

    default public void swingHand(@NotNull EquipmentSlot hand) {
        Preconditions.checkArgument(hand != null && hand.isHand(), String.format("Expected a valid hand, got \"%s\" instead!", new Object[]{hand}));
        if (hand == EquipmentSlot.HAND) {
            this.swingMainHand();
        } else {
            this.swingOffHand();
        }
    }

    public void knockback(double var1, double var3, double var5);

    public void broadcastSlotBreak(@NotNull EquipmentSlot var1);

    public void broadcastSlotBreak(@NotNull EquipmentSlot var1, @NotNull Collection<Player> var2);

    @NotNull
    public ItemStack damageItemStack(@NotNull ItemStack var1, int var2);

    public void damageItemStack(@NotNull EquipmentSlot var1, int var2);

    public float getBodyYaw();

    public void setBodyYaw(float var1);

    public boolean canUseEquipmentSlot(@NotNull EquipmentSlot var1);

    @ApiStatus.Experimental
    @NotNull
    public CombatTracker getCombatTracker();

    public void setWaypointStyle(@Nullable Key var1);

    public void setWaypointColor(@Nullable Color var1);

    @NotNull
    public Key getWaypointStyle();

    @Nullable
    public Color getWaypointColor();
}

