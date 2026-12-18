// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Color;
import net.kyori.adventure.key.Key;
import io.papermc.paper.world.damagesource.CombatTracker;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.Contract;
import org.bukkit.Sound;
import org.bukkit.entity.memory.MemoryKey;
import java.util.UUID;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.potion.PotionEffectType;
import java.util.Collection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import com.destroystokyo.paper.entity.TargetEntityInfo;
import org.bukkit.FluidCollisionMode;
import org.bukkit.block.BlockFace;
import com.destroystokyo.paper.block.TargetBlockInfo;
import org.bukkit.block.Block;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Material;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import io.papermc.paper.entity.Frictional;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.attribute.Attributable;

public interface LivingEntity extends Attributable, Damageable, ProjectileSource, Frictional
{
    double getEyeHeight();
    
    double getEyeHeight(final boolean p0);
    
    @NotNull
    Location getEyeLocation();
    
    @NotNull
    List<Block> getLineOfSight(@Nullable final Set<Material> p0, final int p1);
    
    @NotNull
    Block getTargetBlock(@Nullable final Set<Material> p0, final int p1);
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    default Block getTargetBlock(final int maxDistance) {
        return this.getTargetBlock(maxDistance, TargetBlockInfo.FluidMode.NEVER);
    }
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    Block getTargetBlock(final int p0, @NotNull final TargetBlockInfo.FluidMode p1);
    
    @Nullable
    default BlockFace getTargetBlockFace(final int maxDistance) {
        return this.getTargetBlockFace(maxDistance, FluidCollisionMode.NEVER);
    }
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    BlockFace getTargetBlockFace(final int p0, @NotNull final TargetBlockInfo.FluidMode p1);
    
    @Nullable
    BlockFace getTargetBlockFace(final int p0, @NotNull final FluidCollisionMode p1);
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    default TargetBlockInfo getTargetBlockInfo(final int maxDistance) {
        return this.getTargetBlockInfo(maxDistance, TargetBlockInfo.FluidMode.NEVER);
    }
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    TargetBlockInfo getTargetBlockInfo(final int p0, @NotNull final TargetBlockInfo.FluidMode p1);
    
    @Nullable
    default Entity getTargetEntity(final int maxDistance) {
        return this.getTargetEntity(maxDistance, false);
    }
    
    @Nullable
    Entity getTargetEntity(final int p0, final boolean p1);
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    default TargetEntityInfo getTargetEntityInfo(final int maxDistance) {
        return this.getTargetEntityInfo(maxDistance, false);
    }
    
    @Nullable
    default RayTraceResult rayTraceEntities(final int maxDistance) {
        return this.rayTraceEntities(maxDistance, false);
    }
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    @Nullable
    TargetEntityInfo getTargetEntityInfo(final int p0, final boolean p1);
    
    @Nullable
    RayTraceResult rayTraceEntities(final int p0, final boolean p1);
    
    @NotNull
    List<Block> getLastTwoTargetBlocks(@Nullable final Set<Material> p0, final int p1);
    
    @Nullable
    default Block getTargetBlockExact(final int maxDistance) {
        return this.getTargetBlockExact(maxDistance, FluidCollisionMode.NEVER);
    }
    
    @Nullable
    Block getTargetBlockExact(final int p0, @NotNull final FluidCollisionMode p1);
    
    @Nullable
    default RayTraceResult rayTraceBlocks(final double maxDistance) {
        return this.rayTraceBlocks(maxDistance, FluidCollisionMode.NEVER);
    }
    
    @Nullable
    RayTraceResult rayTraceBlocks(final double p0, @NotNull final FluidCollisionMode p1);
    
    int getRemainingAir();
    
    void setRemainingAir(final int p0);
    
    int getMaximumAir();
    
    void setMaximumAir(final int p0);
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    @Nullable
    ItemStack getItemInUse();
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    int getItemInUseTicks();
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    void setItemInUseTicks(final int p0);
    
    int getArrowCooldown();
    
    void setArrowCooldown(final int p0);
    
    int getArrowsInBody();
    
    default void setArrowsInBody(final int count) {
        this.setArrowsInBody(count, false);
    }
    
    void setArrowsInBody(final int p0, final boolean p1);
    
    @Deprecated(since = "1.21.10")
    default void setNextArrowRemoval(final int ticks) {
        this.setArrowCooldown(ticks);
    }
    
    @Deprecated(since = "1.21.10")
    default int getNextArrowRemoval() {
        return this.getArrowCooldown();
    }
    
    int getBeeStingerCooldown();
    
    void setBeeStingerCooldown(final int p0);
    
    int getBeeStingersInBody();
    
    void setBeeStingersInBody(final int p0);
    
    @Deprecated(since = "1.21.10")
    default void setNextBeeStingerRemoval(final int ticks) {
        this.setBeeStingerCooldown(ticks);
    }
    
    @Deprecated(since = "1.21.10")
    default int getNextBeeStingerRemoval() {
        return this.getBeeStingerCooldown();
    }
    
    int getMaximumNoDamageTicks();
    
    void setMaximumNoDamageTicks(final int p0);
    
    double getLastDamage();
    
    void setLastDamage(final double p0);
    
    int getNoDamageTicks();
    
    void setNoDamageTicks(final int p0);
    
    int getNoActionTicks();
    
    void setNoActionTicks(final int p0);
    
    @Nullable
    Player getKiller();
    
    void setKiller(@Nullable final Player p0);
    
    default boolean addPotionEffect(@NotNull final PotionEffect effect) {
        return this.addPotionEffect(effect, false);
    }
    
    @Deprecated(since = "1.15.2")
    boolean addPotionEffect(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean addPotionEffects(@NotNull final Collection<PotionEffect> p0);
    
    boolean hasPotionEffect(@NotNull final PotionEffectType p0);
    
    @Nullable
    PotionEffect getPotionEffect(@NotNull final PotionEffectType p0);
    
    void removePotionEffect(@NotNull final PotionEffectType p0);
    
    @NotNull
    Collection<PotionEffect> getActivePotionEffects();
    
    boolean clearActivePotionEffects();
    
    boolean hasLineOfSight(@NotNull final Entity p0);
    
    boolean hasLineOfSight(@NotNull final Location p0);
    
    boolean getRemoveWhenFarAway();
    
    void setRemoveWhenFarAway(final boolean p0);
    
    @Nullable
    EntityEquipment getEquipment();
    
    void setCanPickupItems(final boolean p0);
    
    boolean getCanPickupItems();
    
    boolean isLeashed();
    
    @NotNull
    Entity getLeashHolder() throws IllegalStateException;
    
    boolean setLeashHolder(@Nullable final Entity p0);
    
    boolean isGliding();
    
    void setGliding(final boolean p0);
    
    boolean isSwimming();
    
    @Deprecated
    void setSwimming(final boolean p0);
    
    boolean isRiptiding();
    
    void setRiptiding(final boolean p0);
    
    boolean isSleeping();
    
    boolean isClimbing();
    
    void setAI(final boolean p0);
    
    boolean hasAI();
    
    void attack(@NotNull final Entity p0);
    
    void swingMainHand();
    
    void swingOffHand();
    
    void playHurtAnimation(final float p0);
    
    void setCollidable(final boolean p0);
    
    boolean isCollidable();
    
    @NotNull
    Set<UUID> getCollidableExemptions();
    
    @Nullable
     <T> T getMemory(@NotNull final MemoryKey<T> p0);
    
     <T> void setMemory(@NotNull final MemoryKey<T> p0, @Nullable final T p1);
    
    @Nullable
    Sound getHurtSound();
    
    @Nullable
    Sound getDeathSound();
    
    @NotNull
    Sound getFallDamageSound(final int p0);
    
    @NotNull
    Sound getFallDamageSoundSmall();
    
    @NotNull
    Sound getFallDamageSoundBig();
    
    @NotNull
    Sound getDrinkingSound(@NotNull final ItemStack p0);
    
    @NotNull
    Sound getEatingSound(@NotNull final ItemStack p0);
    
    boolean canBreatheUnderwater();
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    @NotNull
    @Contract("-> fail")
    EntityCategory getCategory();
    
    @Deprecated
    default int getArrowsStuck() {
        return this.getArrowsInBody();
    }
    
    @Deprecated
    default void setArrowsStuck(final int arrows) {
        this.setArrowsInBody(arrows, true);
    }
    
    @Deprecated(since = "1.21.9")
    default int getShieldBlockingDelay() {
        return 5;
    }
    
    @Deprecated(since = "1.21.9")
    default void setShieldBlockingDelay(final int delay) {
    }
    
    float getSidewaysMovement();
    
    float getUpwardsMovement();
    
    float getForwardsMovement();
    
    @ApiStatus.Experimental
    void startUsingItem(@NotNull final EquipmentSlot p0);
    
    @ApiStatus.Experimental
    void completeUsingActiveItem();
    
    ItemStack getActiveItem();
    
    void clearActiveItem();
    
    int getActiveItemRemainingTime();
    
    void setActiveItemRemainingTime(final int p0);
    
    boolean hasActiveItem();
    
    int getActiveItemUsedTime();
    
    EquipmentSlot getActiveItemHand();
    
    @ApiStatus.Obsolete(since = "1.20.4")
    default int getItemUseRemainingTime() {
        return this.getActiveItemRemainingTime();
    }
    
    @ApiStatus.Obsolete(since = "1.20.4")
    default int getHandRaisedTime() {
        return this.getActiveItemUsedTime();
    }
    
    @ApiStatus.Obsolete(since = "1.20.4")
    default boolean isHandRaised() {
        return this.hasActiveItem();
    }
    
    @NotNull
    @ApiStatus.Obsolete(since = "1.20.4")
    default EquipmentSlot getHandRaised() {
        return this.getActiveItemHand();
    }
    
    boolean isJumping();
    
    void setJumping(final boolean p0);
    
    default void playPickupItemAnimation(@NotNull final Item item) {
        this.playPickupItemAnimation(item, item.getItemStack().getAmount());
    }
    
    void playPickupItemAnimation(@NotNull final Item p0, final int p1);
    
    float getHurtDirection();
    
    @Deprecated
    void setHurtDirection(final float p0);
    
    default void swingHand(@NotNull final EquipmentSlot hand) {
        Preconditions.checkArgument(hand != null && hand.isHand(), (Object)String.format("Expected a valid hand, got \"%s\" instead!", hand));
        if (hand == EquipmentSlot.HAND) {
            this.swingMainHand();
        }
        else {
            this.swingOffHand();
        }
    }
    
    void knockback(final double p0, final double p1, final double p2);
    
    void broadcastSlotBreak(final EquipmentSlot p0);
    
    void broadcastSlotBreak(final EquipmentSlot p0, @NotNull final Collection<Player> p1);
    
    @NotNull
    ItemStack damageItemStack(@NotNull final ItemStack p0, final int p1);
    
    void damageItemStack(final EquipmentSlot p0, final int p1);
    
    float getBodyYaw();
    
    void setBodyYaw(final float p0);
    
    boolean canUseEquipmentSlot(final EquipmentSlot p0);
    
    @ApiStatus.Experimental
    @NotNull
    CombatTracker getCombatTracker();
    
    void setWaypointStyle(@Nullable final Key p0);
    
    void setWaypointColor(@Nullable final Color p0);
    
    @NotNull
    Key getWaypointStyle();
    
    @Nullable
    Color getWaypointColor();
}
