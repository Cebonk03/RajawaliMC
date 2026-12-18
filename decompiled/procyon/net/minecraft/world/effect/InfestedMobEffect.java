// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import org.joml.Vector3f;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.joml.Vector3fc;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import java.util.function.ToIntFunction;

class InfestedMobEffect extends MobEffect
{
    private final float chanceToSpawn;
    private final ToIntFunction<RandomSource> spawnedCount;
    
    protected InfestedMobEffect(final MobEffectCategory category, final int color, final float chanceToSpawn, final ToIntFunction<RandomSource> spawnedCount) {
        super(category, color, ParticleTypes.INFESTED);
        this.chanceToSpawn = chanceToSpawn;
        this.spawnedCount = spawnedCount;
    }
    
    @Override
    public void onMobHurt(final ServerLevel level, final LivingEntity entity, final int amplifier, final DamageSource damageSource, final float amount) {
        if (entity.getRandom().nextFloat() <= this.chanceToSpawn) {
            for (int i = this.spawnedCount.applyAsInt(entity.getRandom()), i2 = 0; i2 < i; ++i2) {
                this.spawnSilverfish(level, entity, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0, entity.getZ());
            }
        }
    }
    
    private void spawnSilverfish(final ServerLevel level, final LivingEntity entity, final double x, final double y, final double z) {
        final Silverfish silverfish = EntityType.SILVERFISH.create(level, EntitySpawnReason.TRIGGERED);
        if (silverfish != null) {
            final RandomSource random = entity.getRandom();
            final float f = 1.5707964f;
            final float f2 = Mth.randomBetween(random, -1.5707964f, 1.5707964f);
            final Vector3f vector3f = entity.getLookAngle().toVector3f().mul(0.3f).mul(1.0f, 1.5f, 1.0f).rotateY(f2);
            silverfish.snapTo(x, y, z, level.getRandom().nextFloat() * 360.0f, 0.0f);
            silverfish.setDeltaMovement(new Vec3(vector3f));
            if (!level.addFreshEntity(silverfish, CreatureSpawnEvent.SpawnReason.POTION_EFFECT)) {
                return;
            }
            silverfish.playSound(SoundEvents.SILVERFISH_HURT);
        }
    }
}
