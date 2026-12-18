package net.minecraft.world.entity.boss.enderdragon.phases;

import com.destroystokyo.paper.event.entity.EnderDragonFlameEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.jspecify.annotations.Nullable;

public class DragonSittingFlamingPhase extends AbstractDragonSittingPhase {
   private static final int FLAME_DURATION = 200;
   private static final int SITTING_FLAME_ATTACKS_COUNT = 4;
   private static final int WARMUP_TIME = 10;
   private int flameTicks;
   private int flameCount;
   private @Nullable AreaEffectCloud flame;

   public DragonSittingFlamingPhase(EnderDragon dragon) {
      super(dragon);
   }

   @Override
   public void doClientTick() {
      this.flameTicks++;
      if (this.flameTicks % 2 == 0 && this.flameTicks < 10) {
         Vec3 vec3 = super.dragon.getHeadLookVector(1.0F).normalize();
         vec3.yRot((float) (-Math.PI / 4));
         double x = super.dragon.head.getX();
         double y = super.dragon.head.getY(0.5);
         double z = super.dragon.head.getZ();

         for (int i = 0; i < 8; i++) {
            double d = x + super.dragon.getRandom().nextGaussian() / 2.0;
            double d1 = y + super.dragon.getRandom().nextGaussian() / 2.0;
            double d2 = z + super.dragon.getRandom().nextGaussian() / 2.0;

            for (int i1 = 0; i1 < 6; i1++) {
               super.dragon
                  .level()
                  .addParticle(
                     PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), d, d1, d2, -vec3.x * 0.08F * i1, -vec3.y * 0.6F, -vec3.z * 0.08F * i1
                  );
            }

            vec3.yRot((float) (Math.PI / 16));
         }
      }
   }

   @Override
   public void doServerTick(ServerLevel level) {
      this.flameTicks++;
      if (this.flameTicks >= 200) {
         if (this.flameCount >= 4) {
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
         } else {
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
         }
      } else if (this.flameTicks == 10) {
         Vec3 vec3 = new Vec3(super.dragon.head.getX() - super.dragon.getX(), 0.0, super.dragon.head.getZ() - super.dragon.getZ()).normalize();
         float f = 5.0F;
         double d = super.dragon.head.getX() + vec3.x * 5.0 / 2.0;
         double d1 = super.dragon.head.getZ() + vec3.z * 5.0 / 2.0;
         double y = super.dragon.head.getY(0.5);
         double d2 = y;
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(d, y, d1);

         while (level.isEmptyBlock(mutableBlockPos)) {
            if (--d2 < 0.0) {
               d2 = y;
               break;
            }

            mutableBlockPos.set(d, d2, d1);
         }

         d2 = Mth.floor(d2) + 1;
         this.flame = new AreaEffectCloud(level, d, d2, d1);
         this.flame.setOwner(super.dragon);
         this.flame.setRadius(5.0F);
         this.flame.setDuration(200);
         this.flame.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F));
         this.flame.setPotionDurationScale(0.25F);
         this.flame.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE));
         if (new EnderDragonFlameEvent(
               (org.bukkit.entity.EnderDragon)super.dragon.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud)this.flame.getBukkitEntity()
            )
            .callEvent()) {
            level.addFreshEntity(this.flame);
         } else {
            this.end();
         }
      }
   }

   @Override
   public void begin() {
      this.flameTicks = 0;
      this.flameCount++;
   }

   @Override
   public void end() {
      if (this.flame != null) {
         this.flame.discard(EntityRemoveEvent.Cause.DESPAWN);
         this.flame = null;
      }
   }

   @Override
   public EnderDragonPhase<DragonSittingFlamingPhase> getPhase() {
      return EnderDragonPhase.SITTING_FLAMING;
   }

   public void resetFlameCount() {
      this.flameCount = 0;
   }
}
