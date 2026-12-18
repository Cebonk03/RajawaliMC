// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import java.util.List;
import java.util.stream.Stream;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Predicate;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;

public class FollowFlockLeaderGoal extends Goal
{
    private static final int INTERVAL_TICKS = 200;
    private final AbstractSchoolingFish mob;
    private int timeToRecalcPath;
    private int nextStartTick;
    
    public FollowFlockLeaderGoal(final AbstractSchoolingFish mob) {
        this.mob = mob;
        this.nextStartTick = this.nextStartTick(mob);
    }
    
    protected int nextStartTick(final AbstractSchoolingFish taskOwner) {
        return Goal.reducedTickDelay(200 + taskOwner.getRandom().nextInt(200) % 20);
    }
    
    @Override
    public boolean canUse() {
        if (this.mob.hasFollowers()) {
            return false;
        }
        if (this.mob.isFollower()) {
            return true;
        }
        if (this.nextStartTick > 0) {
            --this.nextStartTick;
            return false;
        }
        this.nextStartTick = this.nextStartTick(this.mob);
        final Predicate<AbstractSchoolingFish> predicate = fish -> fish.canBeFollowed() || !fish.isFollower();
        final List<? extends AbstractSchoolingFish> entitiesOfClass = this.mob.level().getEntitiesOfClass(this.mob.getClass(), this.mob.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super AbstractSchoolingFish>)predicate);
        final AbstractSchoolingFish abstractSchoolingFish = DataFixUtils.orElse((Optional<? extends AbstractSchoolingFish>)entitiesOfClass.stream().filter(AbstractSchoolingFish::canBeFollowed).findAny(), this.mob);
        abstractSchoolingFish.addFollowers((Stream<? extends AbstractSchoolingFish>)entitiesOfClass.stream().filter(fish -> !fish.isFollower()));
        return this.mob.isFollower();
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.mob.isFollower() && this.mob.inRangeOfLeader();
    }
    
    @Override
    public void start() {
        this.timeToRecalcPath = 0;
    }
    
    @Override
    public void stop() {
        this.mob.stopFollowing();
    }
    
    @Override
    public void tick() {
        final int timeToRecalcPath = this.timeToRecalcPath - 1;
        this.timeToRecalcPath = timeToRecalcPath;
        if (timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            this.mob.pathToLeader();
        }
    }
}
