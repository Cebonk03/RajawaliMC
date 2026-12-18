// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.golem;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;

public abstract class AbstractGolem extends PathfinderMob
{
    protected AbstractGolem(final EntityType<? extends AbstractGolem> type, final Level level) {
        super(type, level);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return null;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return null;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return null;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
}
