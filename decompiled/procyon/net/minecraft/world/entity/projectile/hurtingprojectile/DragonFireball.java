// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile;

import java.util.Iterator;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class DragonFireball extends AbstractHurtingProjectile
{
    public static final float SPLASH_RANGE = 4.0f;
    
    public DragonFireball(final EntityType<? extends DragonFireball> type, final Level level) {
        super(type, level);
    }
    
    public DragonFireball(final Level level, final LivingEntity owner, final Vec3 movement) {
        super(EntityType.DRAGON_FIREBALL, owner, movement, level);
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if ((result.getType() != HitResult.Type.ENTITY || !this.ownedBy(((EntityHitResult)result).getEntity())) && !this.level().isClientSide()) {
            final List<LivingEntity> entitiesOfClass = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 2.0, 4.0));
            final AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
            final Entity owner = this.getOwner();
            if (owner instanceof final LivingEntity livingEntity2) {
                areaEffectCloud.setOwner(livingEntity2);
            }
            areaEffectCloud.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f));
            areaEffectCloud.setRadius(3.0f);
            areaEffectCloud.setDuration(600);
            areaEffectCloud.setRadiusPerTick((7.0f - areaEffectCloud.getRadius()) / areaEffectCloud.getDuration());
            areaEffectCloud.setPotionDurationScale(0.25f);
            areaEffectCloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
            if (!entitiesOfClass.isEmpty()) {
                for (final LivingEntity livingEntity : entitiesOfClass) {
                    final double d = this.distanceToSqr(livingEntity);
                    if (d < 16.0) {
                        areaEffectCloud.setPos(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
                        break;
                    }
                }
            }
            if (new EnderDragonFireballHitEvent((org.bukkit.entity.DragonFireball)this.getBukkitEntity(), (Collection<org.bukkit.entity.LivingEntity>)entitiesOfClass.stream().map((Function<? super Object, ?>)LivingEntity::getBukkitLivingEntity).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), (org.bukkit.entity.AreaEffectCloud)areaEffectCloud.getBukkitEntity()).callEvent()) {
                this.level().levelEvent(2006, this.blockPosition(), this.isSilent() ? -1 : 1);
                this.level().addFreshEntity(areaEffectCloud, CreatureSpawnEvent.SpawnReason.EXPLOSION);
            }
            else {
                areaEffectCloud.discard(null);
            }
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected ParticleOptions getTrailParticle() {
        return PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f);
    }
    
    @Override
    protected boolean shouldBurn() {
        return false;
    }
}
