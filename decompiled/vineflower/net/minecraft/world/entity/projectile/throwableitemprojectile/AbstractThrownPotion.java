package net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.event.entity.WaterBottleSplashEvent;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityRemoveEvent;

public abstract class AbstractThrownPotion extends ThrowableItemProjectile {
   public static final double SPLASH_RANGE = 4.0;
   protected static final double SPLASH_RANGE_SQ = 16.0;
   public static final Predicate<net.minecraft.world.entity.LivingEntity> WATER_SENSITIVE_OR_ON_FIRE = livingEntity -> livingEntity.isSensitiveToWater()
      || livingEntity.isOnFire();
   private static final Predicate<net.minecraft.world.entity.LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = WATER_SENSITIVE_OR_ON_FIRE.or(
      Axolotl.class::isInstance
   );

   public AbstractThrownPotion(EntityType<? extends AbstractThrownPotion> type, Level level) {
      super(type, level);
   }

   public AbstractThrownPotion(EntityType<? extends AbstractThrownPotion> type, Level level, net.minecraft.world.entity.LivingEntity owner, ItemStack item) {
      super(type, owner, level, item);
   }

   public AbstractThrownPotion(EntityType<? extends AbstractThrownPotion> type, Level level, double x, double y, double z, ItemStack item) {
      super(type, x, y, z, level, item);
   }

   @Override
   protected double getDefaultGravity() {
      return 0.05;
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.level().isClientSide()) {
         ItemStack item = this.getItem();
         Direction direction = result.getDirection();
         BlockPos blockPos = result.getBlockPos();
         BlockPos blockPos1 = blockPos.relative(direction);
         PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         if (potionContents.is(Potions.WATER)) {
            this.dowseFire(blockPos1);
            this.dowseFire(blockPos1.relative(direction.getOpposite()));

            for (Direction direction1 : Direction.Plane.HORIZONTAL) {
               this.dowseFire(blockPos1.relative(direction1));
            }
         }
      }
   }

   @Override
   protected void onHit(HitResult result) {
      super.onHit(result);
      this.splash(result);
   }

   public void splash(HitResult result) {
      if (this.level() instanceof ServerLevel serverLevel) {
         ItemStack item = this.getItem();
         PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         boolean showParticles = true;
         if (potionContents.is(Potions.WATER)) {
            showParticles = this.onHitAsWater(serverLevel, result);
         } else {
            showParticles = this.onHitAsPotion(serverLevel, item, result);
         }

         if (showParticles) {
            int i = potionContents.potion().isPresent() && potionContents.potion().get().value().hasInstantEffects() ? 2007 : 2002;
            serverLevel.levelEvent(i, this.blockPosition(), potionContents.getColor());
         }

         this.discard(EntityRemoveEvent.Cause.HIT);
      }
   }

   private boolean onHitAsWater(ServerLevel level, HitResult result) {
      AABB aabb = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
      Map<LivingEntity, Double> affected = new HashMap<>();
      Set<LivingEntity> rehydrate = new HashSet<>();
      Set<LivingEntity> extinguish = new HashSet<>();

      for (net.minecraft.world.entity.LivingEntity livingEntity : this.level()
         .getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, aabb, APPLY_WATER_GET_ENTITIES_PREDICATE)) {
         if (livingEntity instanceof Axolotl axolotl) {
            rehydrate.add((org.bukkit.entity.Axolotl)axolotl.getBukkitEntity());
         }

         double d = this.distanceToSqr(livingEntity);
         if (d < 16.0) {
            if (livingEntity.isSensitiveToWater()) {
               affected.put(livingEntity.getBukkitLivingEntity(), 1.0);
            }

            if (livingEntity.isOnFire() && livingEntity.isAlive()) {
               extinguish.add(livingEntity.getBukkitLivingEntity());
            }
         }
      }

      WaterBottleSplashEvent event = CraftEventFactory.callWaterBottleSplashEvent(this, result, affected, rehydrate, extinguish);
      if (!event.isCancelled()) {
         for (LivingEntity affectedEntity : event.getToDamage()) {
            ((CraftLivingEntity)affectedEntity).getHandle().hurtServer(level, this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
         }

         for (LivingEntity toExtinguish : event.getToExtinguish()) {
            ((CraftLivingEntity)toExtinguish).getHandle().extinguishFire();
         }

         for (LivingEntity toRehydrate : event.getToRehydrate()) {
            if (((CraftLivingEntity)toRehydrate).getHandle() instanceof Axolotl axolotl) {
               axolotl.rehydrate();
            }
         }
      }

      return !event.isCancelled();
   }

   protected abstract boolean onHitAsPotion(ServerLevel var1, ItemStack var2, HitResult var3);

   private void dowseFire(BlockPos pos) {
      BlockState blockState = this.level().getBlockState(pos);
      if (blockState.is(BlockTags.FIRE)) {
         if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.getFluidState().createLegacyBlock())) {
            this.level().destroyBlock(pos, false, this);
         }
      } else if (AbstractCandleBlock.isLit(blockState)) {
         if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.setValue(AbstractCandleBlock.LIT, false))) {
            AbstractCandleBlock.extinguish(null, blockState, this.level(), pos);
         }
      } else if (CampfireBlock.isLitCampfire(blockState)
         && CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.setValue(CampfireBlock.LIT, false))) {
         this.level().levelEvent(null, 1009, pos, 0);
         CampfireBlock.dowse(this.getOwner(), this.level(), pos, blockState);
         this.level().setBlockAndUpdate(pos, blockState.setValue(CampfireBlock.LIT, false));
      }
   }

   @Override
   public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(net.minecraft.world.entity.LivingEntity entity, DamageSource damageSource) {
      double d = entity.position().x - this.position().x;
      double d1 = entity.position().z - this.position().z;
      return DoubleDoubleImmutablePair.of(d, d1);
   }
}
