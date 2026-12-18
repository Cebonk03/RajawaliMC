// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import java.util.Collection;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface MobGoals
{
     <T extends Mob> void addGoal(final T p0, final int p1, final Goal<T> p2);
    
     <T extends Mob> void removeGoal(final T p0, final Goal<T> p1);
    
     <T extends Mob> void removeAllGoals(final T p0);
    
     <T extends Mob> void removeAllGoals(final T p0, final GoalType p1);
    
     <T extends Mob> void removeGoal(final T p0, final GoalKey<T> p1);
    
     <T extends Mob> boolean hasGoal(final T p0, final GoalKey<T> p1);
    
     <T extends Mob> Goal<T> getGoal(final T p0, final GoalKey<T> p1);
    
     <T extends Mob> Collection<Goal<T>> getGoals(final T p0, final GoalKey<T> p1);
    
     <T extends Mob> Collection<Goal<T>> getAllGoals(final T p0);
    
     <T extends Mob> Collection<Goal<T>> getAllGoals(final T p0, final GoalType p1);
    
     <T extends Mob> Collection<Goal<T>> getAllGoalsWithout(final T p0, final GoalType p1);
    
     <T extends Mob> Collection<Goal<T>> getRunningGoals(final T p0);
    
     <T extends Mob> Collection<Goal<T>> getRunningGoals(final T p0, final GoalType p1);
    
     <T extends Mob> Collection<Goal<T>> getRunningGoalsWithout(final T p0, final GoalType p1);
}
