// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.DifficultyInstance;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.weather.LightningStrikeEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;

public class SkeletonTrapGoal extends Goal
{
    private final SkeletonHorse horse;
    private List<HumanEntity> eligiblePlayers;
    
    public SkeletonTrapGoal(final SkeletonHorse horse) {
        this.horse = horse;
    }
    
    @Override
    public boolean canUse() {
        final List<HumanEntity> nearbyBukkitPlayers = this.horse.level().findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0, EntitySelector.PLAYER_AFFECTS_SPAWNING);
        this.eligiblePlayers = nearbyBukkitPlayers;
        return !nearbyBukkitPlayers.isEmpty();
    }
    
    @Override
    public void tick() {
        final ServerLevel serverLevel = (ServerLevel)this.horse.level();
        if (!new SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse)this.horse.getBukkitEntity(), this.eligiblePlayers).callEvent()) {
            return;
        }
        final DifficultyInstance currentDifficultyAt = serverLevel.getCurrentDifficultyAt(this.horse.blockPosition());
        this.horse.setTrap(false);
        this.horse.setTamed(true);
        this.horse.setAge(0);
        final LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (lightningBolt != null) {
            lightningBolt.snapTo(this.horse.getX(), this.horse.getY(), this.horse.getZ());
            lightningBolt.setVisualOnly(true);
            serverLevel.strikeLightning(lightningBolt, LightningStrikeEvent.Cause.TRAP);
            final Skeleton skeleton = this.createSkeleton(currentDifficultyAt, this.horse);
            if (skeleton != null) {
                skeleton.startRiding(this.horse);
                serverLevel.addFreshEntityWithPassengers(skeleton, CreatureSpawnEvent.SpawnReason.TRAP);
                for (int i = 0; i < 3; ++i) {
                    final AbstractHorse abstractHorse = this.createHorse(currentDifficultyAt);
                    if (abstractHorse != null) {
                        final Skeleton skeleton2 = this.createSkeleton(currentDifficultyAt, abstractHorse);
                        if (skeleton2 != null) {
                            skeleton2.startRiding(abstractHorse);
                            abstractHorse.push(this.horse.getRandom().triangle(0.0, 1.1485), 0.0, this.horse.getRandom().triangle(0.0, 1.1485));
                            serverLevel.addFreshEntityWithPassengers(abstractHorse, CreatureSpawnEvent.SpawnReason.JOCKEY);
                        }
                    }
                }
            }
        }
    }
    
    private AbstractHorse createHorse(final DifficultyInstance difficulty) {
        final SkeletonHorse skeletonHorse = EntityType.SKELETON_HORSE.create(this.horse.level(), EntitySpawnReason.TRIGGERED);
        if (skeletonHorse != null) {
            skeletonHorse.finalizeSpawn((ServerLevelAccessor)this.horse.level(), difficulty, EntitySpawnReason.TRIGGERED, null);
            skeletonHorse.setPos(this.horse.getX(), this.horse.getY(), this.horse.getZ());
            skeletonHorse.invulnerableTime = 60;
            skeletonHorse.setPersistenceRequired();
            skeletonHorse.setTamed(true);
            skeletonHorse.setAge(0);
        }
        return skeletonHorse;
    }
    
    private Skeleton createSkeleton(final DifficultyInstance difficulty, final AbstractHorse horse) {
        final Skeleton skeleton = EntityType.SKELETON.create(horse.level(), EntitySpawnReason.TRIGGERED);
        if (skeleton != null) {
            skeleton.finalizeSpawn((ServerLevelAccessor)horse.level(), difficulty, EntitySpawnReason.TRIGGERED, null);
            skeleton.setPos(horse.getX(), horse.getY(), horse.getZ());
            skeleton.invulnerableTime = 60;
            skeleton.setPersistenceRequired();
            if (skeleton.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            }
            this.enchant(skeleton, EquipmentSlot.MAINHAND, difficulty);
            this.enchant(skeleton, EquipmentSlot.HEAD, difficulty);
        }
        return skeleton;
    }
    
    private void enchant(final Skeleton skeleton, final EquipmentSlot slot, final DifficultyInstance difficulty) {
        final ItemStack itemBySlot = skeleton.getItemBySlot(slot);
        itemBySlot.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        EnchantmentHelper.enchantItemFromProvider(itemBySlot, skeleton.level().registryAccess(), VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT, difficulty, skeleton.getRandom());
        skeleton.setItemSlot(slot, itemBySlot);
    }
}
