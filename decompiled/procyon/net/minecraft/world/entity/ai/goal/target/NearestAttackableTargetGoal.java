// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.LivingEntity;

public class NearestAttackableTargetGoal<T extends LivingEntity> extends TargetGoal
{
    private static final int DEFAULT_RANDOM_INTERVAL = 10;
    protected final Class<T> targetType;
    protected final int randomInterval;
    protected LivingEntity target;
    protected TargetingConditions targetConditions;
    public boolean isTargettingPlayer;
    
    public NearestAttackableTargetGoal(final Mob mob, final Class<T> targetType, final boolean mustSee) {
        this(mob, targetType, 10, mustSee, false, null);
    }
    
    public NearestAttackableTargetGoal(final Mob mob, final Class<T> targetType, final boolean mustSee, final TargetingConditions.Selector selector) {
        this(mob, targetType, 10, mustSee, false, selector);
    }
    
    public NearestAttackableTargetGoal(final Mob mob, final Class<T> targetType, final boolean mustSee, final boolean mustReach) {
        this(mob, targetType, 10, mustSee, mustReach, null);
    }
    
    public NearestAttackableTargetGoal(final Mob mob, final Class<T> targetType, final int interval, final boolean mustSee, final boolean mustReach, final TargetingConditions.Selector selector) {
        super(mob, mustSee, mustReach);
        this.targetType = targetType;
        this.randomInterval = Goal.reducedTickDelay(interval);
        this.setFlags(EnumSet.of(Flag.TARGET));
        this.targetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(selector);
        this.isTargettingPlayer = (targetType == Player.class || targetType == ServerPlayer.class);
    }
    
    @Override
    public boolean canUse() {
        if (this.randomInterval > 0 && super.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
        }
        this.findTarget();
        return this.target != null;
    }
    
    protected AABB getTargetSearchArea(final double targetDistance) {
        return super.mob.getBoundingBox().inflate(targetDistance, targetDistance, targetDistance);
    }
    
    protected void findTarget() {
        final ServerLevel serverLevel = Goal.getServerLevel(super.mob);
        if (!this.isTargettingPlayer) {
            this.target = serverLevel.getNearestEntity((List<? extends LivingEntity>)super.mob.level().getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), entity -> true), this.getTargetConditions(), (LivingEntity)super.mob, super.mob.getX(), super.mob.getEyeY(), super.mob.getZ());
        }
        else {
            this.target = serverLevel.getNearestPlayer(this.getTargetConditions(), super.mob, super.mob.getX(), super.mob.getEyeY(), super.mob.getZ());
        }
    }
    
    @Override
    public void start() {
        super.mob.setTarget(this.target, (this.target instanceof ServerPlayer) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
        super.start();
    }
    
    public void setTarget(final LivingEntity target) {
        this.target = target;
    }
    
    private TargetingConditions getTargetConditions() {
        return this.targetConditions.range(this.getFollowDistance());
    }
}
