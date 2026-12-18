// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public abstract class AbstractDragonSittingPhase extends AbstractDragonPhaseInstance
{
    public AbstractDragonSittingPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public boolean isSitting() {
        return true;
    }
    
    @Override
    public float onHurt(final DamageSource damageSource, final float amount) {
        if (!(damageSource.getDirectEntity() instanceof AbstractArrow) && !(damageSource.getDirectEntity() instanceof WindCharge)) {
            return super.onHurt(damageSource, amount);
        }
        damageSource.getDirectEntity().igniteForSeconds(1.0f);
        return 0.0f;
    }
}
