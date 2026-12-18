// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import java.util.EnumSet;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Mob;

@NullMarked
public interface Goal<T extends Mob>
{
    boolean shouldActivate();
    
    default boolean shouldStayActive() {
        return this.shouldActivate();
    }
    
    default void start() {
    }
    
    default void stop() {
    }
    
    default void tick() {
    }
    
    GoalKey<T> getKey();
    
    EnumSet<GoalType> getTypes();
}
