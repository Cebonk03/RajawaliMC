// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import net.minecraft.world.entity.ai.goal.GoalSelector;
import java.util.EnumSet;
import java.util.Set;
import java.util.HashSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import java.util.LinkedList;
import org.bukkit.craftbukkit.entity.CraftMob;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperMobGoals implements MobGoals
{
    @Override
    public <T extends Mob> void addGoal(final T mob, final int priority, final Goal<T> goal) {
        final CraftMob craftMob = (CraftMob)mob;
        net.minecraft.world.entity.ai.goal.Goal mojangGoal;
        if (goal instanceof final PaperGoal paperGoal2) {
            final PaperGoal<?> paperGoal = paperGoal2;
            mojangGoal = paperGoal.getHandle();
        }
        else {
            mojangGoal = new PaperCustomGoal<Object>(goal);
        }
        this.getHandle(craftMob, goal.getTypes()).addGoal(priority, mojangGoal);
    }
    
    @Override
    public <T extends Mob> void removeGoal(final T mob, final Goal<T> goal) {
        final CraftMob craftMob = (CraftMob)mob;
        if (goal instanceof PaperCustomGoal) {
            this.getHandle(craftMob, goal.getTypes()).removeGoal((net.minecraft.world.entity.ai.goal.Goal)goal);
        }
        else if (goal instanceof final PaperGoal paperGoal) {
            this.getHandle(craftMob, goal.getTypes()).removeGoal(paperGoal.getHandle());
        }
        else {
            final List<net.minecraft.world.entity.ai.goal.Goal> toRemove = new LinkedList<net.minecraft.world.entity.ai.goal.Goal>();
            for (final WrappedGoal item : this.getHandle(craftMob, goal.getTypes()).getAvailableGoals()) {
                if (item.getGoal() instanceof PaperCustomGoal && ((PaperCustomGoal)item.getGoal()).getHandle() == goal) {
                    toRemove.add(item.getGoal());
                }
            }
            for (final net.minecraft.world.entity.ai.goal.Goal g : toRemove) {
                this.getHandle(craftMob, goal.getTypes()).removeGoal(g);
            }
        }
    }
    
    @Override
    public <T extends Mob> void removeAllGoals(final T mob) {
        for (final GoalType type : GoalType.values()) {
            this.removeAllGoals(mob, type);
        }
    }
    
    @Override
    public <T extends Mob> void removeAllGoals(final T mob, final GoalType type) {
        for (final Goal<T> goal : this.getAllGoals(mob, type)) {
            this.removeGoal(mob, goal);
        }
    }
    
    @Override
    public <T extends Mob> void removeGoal(final T mob, final GoalKey<T> key) {
        for (final Goal<T> goal : this.getGoals(mob, key)) {
            this.removeGoal(mob, goal);
        }
    }
    
    @Override
    public <T extends Mob> boolean hasGoal(final T mob, final GoalKey<T> key) {
        for (final Goal<T> g : this.getAllGoals(mob)) {
            if (g.getKey().equals(key)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public <T extends Mob> Goal<T> getGoal(final T mob, final GoalKey<T> key) {
        for (final Goal<T> g : this.getAllGoals(mob)) {
            if (g.getKey().equals(key)) {
                return g;
            }
        }
        return null;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getGoals(final T mob, final GoalKey<T> key) {
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final Goal<T> g : this.getAllGoals(mob)) {
            if (g.getKey().equals(key)) {
                goals.add(g);
            }
        }
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getAllGoals(final T mob) {
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final GoalType type : GoalType.values()) {
            goals.addAll(this.getAllGoals(mob, type));
        }
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getAllGoals(final T mob, final GoalType type) {
        final CraftMob craftMob = (CraftMob)mob;
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final WrappedGoal item : this.getHandle(craftMob, type).getAvailableGoals()) {
            if (!item.getGoal().hasFlag(MobGoalHelper.paperToVanilla(type))) {
                continue;
            }
            if (item.getGoal() instanceof final PaperCustomGoal paperCustomGoal) {
                goals.add(paperCustomGoal.getHandle());
            }
            else {
                goals.add(item.getGoal().asPaperGoal());
            }
        }
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getAllGoalsWithout(final T mob, final GoalType type) {
        final CraftMob craftMob = (CraftMob)mob;
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final GoalType internalType : GoalType.values()) {
            if (internalType != type) {
                for (final WrappedGoal item : this.getHandle(craftMob, internalType).getAvailableGoals()) {
                    if (item.getGoal().hasFlag(MobGoalHelper.paperToVanilla(type))) {
                        continue;
                    }
                    if (item.getGoal() instanceof final PaperCustomGoal paperCustomGoal) {
                        goals.add(paperCustomGoal.getHandle());
                    }
                    else {
                        goals.add(item.getGoal().asPaperGoal());
                    }
                }
            }
        }
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getRunningGoals(final T mob) {
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final GoalType type : GoalType.values()) {
            goals.addAll(this.getRunningGoals(mob, type));
        }
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getRunningGoals(final T mob, final GoalType type) {
        final CraftMob craftMob = (CraftMob)mob;
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        this.getHandle(craftMob, type).getAvailableGoals().stream().filter(WrappedGoal::isRunning).filter(item -> item.getGoal().hasFlag(MobGoalHelper.paperToVanilla(type))).forEach(item -> {
            if (item.getGoal() instanceof final PaperCustomGoal paperCustomGoal) {
                goals.add(paperCustomGoal.getHandle());
            }
            else {
                goals.add(item.getGoal().asPaperGoal());
            }
            return;
        });
        return goals;
    }
    
    @Override
    public <T extends Mob> Collection<Goal<T>> getRunningGoalsWithout(final T mob, final GoalType type) {
        final CraftMob craftMob = (CraftMob)mob;
        final Set<Goal<T>> goals = new HashSet<Goal<T>>();
        for (final GoalType internalType : GoalType.values()) {
            if (internalType != type) {
                this.getHandle(craftMob, internalType).getAvailableGoals().stream().filter(WrappedGoal::isRunning).filter(item -> !item.getGoal().hasFlag(MobGoalHelper.paperToVanilla(type))).forEach(item -> {
                    if (item.getGoal() instanceof final PaperCustomGoal paperCustomGoal) {
                        goals.add(paperCustomGoal.getHandle());
                    }
                    else {
                        goals.add(item.getGoal().asPaperGoal());
                    }
                    return;
                });
            }
        }
        return goals;
    }
    
    private GoalSelector getHandle(final CraftMob mob, final EnumSet<GoalType> types) {
        if (types.contains(GoalType.TARGET)) {
            return mob.getHandle().targetSelector;
        }
        return mob.getHandle().goalSelector;
    }
    
    private GoalSelector getHandle(final CraftMob mob, final GoalType type) {
        if (type == GoalType.TARGET) {
            return mob.getHandle().targetSelector;
        }
        return mob.getHandle().goalSelector;
    }
}
