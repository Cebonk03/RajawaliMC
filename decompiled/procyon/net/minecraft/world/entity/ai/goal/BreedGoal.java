// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class BreedGoal extends Goal
{
    private static final TargetingConditions PARTNER_TARGETING;
    protected final Animal animal;
    private final Class<? extends Animal> partnerClass;
    protected final ServerLevel level;
    protected Animal partner;
    private int loveTime;
    private final double speedModifier;
    
    public BreedGoal(final Animal animal, final double speedModifier) {
        this(animal, speedModifier, animal.getClass());
    }
    
    public BreedGoal(final Animal animal, final double speedModifier, final Class<? extends Animal> partnerClass) {
        this.animal = animal;
        this.level = Goal.getServerLevel(animal);
        this.partnerClass = partnerClass;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        if (!this.animal.isInLove()) {
            return false;
        }
        this.partner = this.getFreePartner();
        return this.partner != null;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.partner.isAlive() && this.partner.isInLove() && this.loveTime < 60 && !this.partner.isPanicking();
    }
    
    @Override
    public void stop() {
        this.partner = null;
        this.loveTime = 0;
    }
    
    @Override
    public void tick() {
        this.animal.getLookControl().setLookAt(this.partner, 10.0f, (float)this.animal.getMaxHeadXRot());
        this.animal.getNavigation().moveTo(this.partner, this.speedModifier);
        ++this.loveTime;
        if (this.loveTime >= this.adjustedTickDelay(60) && this.animal.distanceToSqr(this.partner) < 9.0) {
            this.breed();
        }
    }
    
    private Animal getFreePartner() {
        final List<? extends Animal> nearbyEntities = this.level.getNearbyEntities(this.partnerClass, BreedGoal.PARTNER_TARGETING, this.animal, this.animal.getBoundingBox().inflate(8.0));
        double d = Double.MAX_VALUE;
        Animal animal = null;
        for (final Animal animal2 : nearbyEntities) {
            if (this.animal.canMate(animal2) && !animal2.isPanicking() && this.animal.distanceToSqr(animal2) < d) {
                animal = animal2;
                d = this.animal.distanceToSqr(animal2);
            }
        }
        return animal;
    }
    
    protected void breed() {
        this.animal.spawnChildFromBreeding(this.level, this.partner);
    }
    
    static {
        PARTNER_TARGETING = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();
    }
}
