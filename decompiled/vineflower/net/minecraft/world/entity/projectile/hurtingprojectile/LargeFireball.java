package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.entity.Explosive;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

public class LargeFireball extends Fireball {
   private static final byte DEFAULT_EXPLOSION_POWER = 1;
   public int explosionPower = 1;

   public LargeFireball(EntityType<? extends LargeFireball> type, Level level) {
      super(type, level);
      super.isIncendiary = level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
   }

   public LargeFireball(Level level, LivingEntity owner, Vec3 movement, int explosionPower) {
      super(EntityType.FIREBALL, owner, movement, level);
      this.explosionPower = explosionPower;
      super.isIncendiary = level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
   }

   @Override
   protected void onHit(HitResult result) {
      super.onHit(result);
      if (this.level() instanceof ServerLevel serverLevel) {
         ExplosionPrimeEvent event = new ExplosionPrimeEvent((Explosive)this.getBukkitEntity());
         if (event.callEvent()) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
         }

         this.discard(EntityRemoveEvent.Cause.HIT);
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (this.level() instanceof ServerLevel serverLevel) {
         Entity var6 = result.getEntity();
         Entity owner = this.getOwner();
         DamageSource damageSource = this.damageSources().fireball(this, owner);
         var6.hurtServer(serverLevel, damageSource, 6.0F);
         EnchantmentHelper.doPostAttackEffects(serverLevel, var6, damageSource);
      }
   }

   @Override
   protected void addAdditionalSaveData(ValueOutput output) {
      super.addAdditionalSaveData(output);
      output.putByte("ExplosionPower", (byte)this.explosionPower);
   }

   @Override
   protected void readAdditionalSaveData(ValueInput input) {
      super.readAdditionalSaveData(input);
      super.bukkitYield = this.explosionPower = input.getByteOr("ExplosionPower", (byte)1);
   }
}
