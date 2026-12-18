// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Nautilus extends AbstractNautilus
{
    private static final int NAUTILUS_TOTAL_AIR_SUPPLY = 300;
    
    public Nautilus(final EntityType<? extends Nautilus> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected Brain.Provider<Nautilus> brainProvider() {
        return NautilusAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return NautilusAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Nautilus> getBrain() {
        return (Brain<Nautilus>)super.getBrain();
    }
    
    @Override
    public Nautilus getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Nautilus nautilus = EntityType.NAUTILUS.create(level, EntitySpawnReason.BREEDING);
        if (nautilus != null && this.isTame()) {
            nautilus.setOwnerReference(this.getOwnerReference());
            nautilus.setTame(true, true);
        }
        return nautilus;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        final ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("nautilusBrain");
        this.getBrain().tick(level, this);
        profilerFiller.pop();
        profilerFiller.push("nautilusActivityUpdate");
        NautilusAi.updateActivity(this);
        profilerFiller.pop();
        super.customServerAiStep(level);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isBaby()) {
            return this.isUnderWater() ? SoundEvents.BABY_NAUTILUS_AMBIENT : SoundEvents.BABY_NAUTILUS_AMBIENT_ON_LAND;
        }
        return this.isUnderWater() ? SoundEvents.NAUTILUS_AMBIENT : SoundEvents.NAUTILUS_AMBIENT_ON_LAND;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        if (this.isBaby()) {
            return this.isUnderWater() ? SoundEvents.BABY_NAUTILUS_HURT : SoundEvents.BABY_NAUTILUS_HURT_ON_LAND;
        }
        return this.isUnderWater() ? SoundEvents.NAUTILUS_HURT : SoundEvents.NAUTILUS_HURT_ON_LAND;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        if (this.isBaby()) {
            return this.isUnderWater() ? SoundEvents.BABY_NAUTILUS_DEATH : SoundEvents.BABY_NAUTILUS_DEATH_ON_LAND;
        }
        return this.isUnderWater() ? SoundEvents.NAUTILUS_DEATH : SoundEvents.NAUTILUS_DEATH_ON_LAND;
    }
    
    @Override
    protected SoundEvent getDashSound() {
        return this.isUnderWater() ? SoundEvents.NAUTILUS_DASH : SoundEvents.NAUTILUS_DASH_ON_LAND;
    }
    
    @Override
    protected SoundEvent getDashReadySound() {
        return this.isUnderWater() ? SoundEvents.NAUTILUS_DASH_READY : SoundEvents.NAUTILUS_DASH_READY_ON_LAND;
    }
    
    @Override
    protected void playEatingSound() {
        final SoundEvent soundEvent = this.isBaby() ? SoundEvents.BABY_NAUTILUS_EAT : SoundEvents.NAUTILUS_EAT;
        this.makeSound(soundEvent);
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return this.isBaby() ? SoundEvents.BABY_NAUTILUS_SWIM : SoundEvents.NAUTILUS_SWIM;
    }
    
    @Override
    public int getMaxAirSupply() {
        return super.maxAirTicks;
    }
    
    @Override
    public int getDefaultMaxAirSupply() {
        return 300;
    }
    
    protected void handleAirSupply(final ServerLevel level, final int airSupply) {
        if (this.isAlive() && !this.isInWater()) {
            this.setAirSupply(airSupply - 1);
            if (this.getAirSupply() <= -20) {
                this.setAirSupply(0);
                this.hurtServer(level, this.damageSources().dryOut(), 2.0f);
            }
        }
        else {
            this.setAirSupply(super.maxAirTicks);
        }
    }
    
    @Override
    public void baseTick() {
        final int airSupply = this.getAirSupply();
        super.baseTick();
        if (!this.isNoAi()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.handleAirSupply(serverLevel, airSupply);
            }
        }
    }
    
    @Override
    public boolean canBeLeashed() {
        return !this.isAggravated();
    }
}
