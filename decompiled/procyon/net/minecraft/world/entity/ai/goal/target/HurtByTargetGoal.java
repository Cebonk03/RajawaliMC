// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.TamableAnimal;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class HurtByTargetGoal extends TargetGoal
{
    private static final TargetingConditions HURT_BY_TARGETING;
    private static final int ALERT_RANGE_Y = 10;
    private boolean alertSameType;
    private int timestamp;
    private final Class<?>[] toIgnoreDamage;
    private Class<?>[] toIgnoreAlert;
    
    public HurtByTargetGoal(final PathfinderMob mob, final Class<?>... toIgnoreDamage) {
        super(mob, true);
        this.toIgnoreDamage = toIgnoreDamage;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }
    
    @Override
    public boolean canUse() {
        final int lastHurtByMobTimestamp = super.mob.getLastHurtByMobTimestamp();
        final LivingEntity lastHurtByMob = super.mob.getLastHurtByMob();
        if (lastHurtByMobTimestamp == this.timestamp || lastHurtByMob == null) {
            return false;
        }
        if (lastHurtByMob.getType() == EntityType.PLAYER && Goal.getServerLevel(super.mob).getGameRules().get(GameRules.UNIVERSAL_ANGER)) {
            return false;
        }
        for (final Class<?> clazz : this.toIgnoreDamage) {
            if (clazz.isAssignableFrom(lastHurtByMob.getClass())) {
                return false;
            }
        }
        return this.canAttack(lastHurtByMob, HurtByTargetGoal.HURT_BY_TARGETING);
    }
    
    public HurtByTargetGoal setAlertOthers(final Class<?>... reinforcementTypes) {
        this.alertSameType = true;
        this.toIgnoreAlert = reinforcementTypes;
        return this;
    }
    
    @Override
    public void start() {
        super.mob.setTarget(super.mob.getLastHurtByMob(), EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY);
        super.targetMob = super.mob.getTarget();
        this.timestamp = super.mob.getLastHurtByMobTimestamp();
        super.unseenMemoryTicks = 300;
        if (this.alertSameType) {
            this.alertOthers();
        }
        super.start();
    }
    
    protected void alertOthers() {
        final double followDistance = this.getFollowDistance();
        final AABB aabb = AABB.unitCubeFromLowerCorner(super.mob.position()).inflate(followDistance, 10.0, followDistance);
        final List<? extends Mob> entitiesOfClass = super.mob.level().getEntitiesOfClass(super.mob.getClass(), aabb, (Predicate<? super Mob>)EntitySelector.NO_SPECTATORS);
        for (final Mob mob : entitiesOfClass) {
            if (super.mob != mob && mob.getTarget() == null && (!(super.mob instanceof TamableAnimal) || ((TamableAnimal)super.mob).getOwner() == ((TamableAnimal)mob).getOwner()) && !mob.isAlliedTo(super.mob.getLastHurtByMob())) {
                if (this.toIgnoreAlert != null) {
                    boolean flag = false;
                    for (final Class<?> clazz : this.toIgnoreAlert) {
                        if (mob.getClass() == clazz) {
                            flag = true;
                            break;
                        }
                    }
                    if (flag) {
                        continue;
                    }
                }
                this.alertOther(mob, super.mob.getLastHurtByMob());
            }
        }
    }
    
    protected void alertOther(final Mob mob, final LivingEntity target) {
        mob.setTarget(target, EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY);
    }
    
    static {
        HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
    }
}
