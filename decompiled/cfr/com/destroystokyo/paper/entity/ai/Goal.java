/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.entity.ai;

import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import java.util.EnumSet;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Goal<T extends Mob> {
    public boolean shouldActivate();

    default public boolean shouldStayActive() {
        return this.shouldActivate();
    }

    default public void start() {
    }

    default public void stop() {
    }

    default public void tick() {
    }

    public GoalKey<T> getKey();

    public EnumSet<GoalType> getTypes();
}

