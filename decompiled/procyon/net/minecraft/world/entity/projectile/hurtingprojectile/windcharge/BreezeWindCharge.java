// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class BreezeWindCharge extends AbstractWindCharge
{
    private static final float RADIUS = 3.0f;
    
    public BreezeWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
    }
    
    public BreezeWindCharge(final Breeze breeze, final Level level) {
        super(EntityType.BREEZE_WIND_CHARGE, level, breeze, breeze.getX(), breeze.getFiringYPosition(), breeze.getZ());
    }
    
    @Override
    public void explode(final Vec3 pos) {
        final ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent(this, 3.0f, false);
        if (event.isCancelled()) {
            return;
        }
        this.level().explode(this, null, AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR, pos.x(), pos.y(), pos.z(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(), SoundEvents.BREEZE_WIND_CHARGE_BURST);
    }
}
