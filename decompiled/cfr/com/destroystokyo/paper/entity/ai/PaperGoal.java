/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.entity.ai;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.destroystokyo.paper.entity.ai.MobGoalHelper;
import java.util.EnumSet;
import org.bukkit.entity.Mob;

public class PaperGoal<T extends Mob>
implements Goal<T> {
    private final net.minecraft.world.entity.ai.goal.Goal handle;
    private final GoalKey<T> key;
    private final EnumSet<GoalType> types;
    private static transient /* synthetic */ String EoywKESmAw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperGoal(net.minecraft.world.entity.ai.goal.Goal handle) {
        this.handle = handle;
        this.key = MobGoalHelper.getKey(handle.getClass());
        this.types = MobGoalHelper.vanillaToPaper(handle);
    }

    public net.minecraft.world.entity.ai.goal.Goal getHandle() {
        return this.handle;
    }

    @Override
    public boolean shouldActivate() {
        return this.handle.canUse();
    }

    @Override
    public boolean shouldStayActive() {
        return this.handle.canContinueToUse();
    }

    @Override
    public void start() {
        this.handle.start();
    }

    @Override
    public void stop() {
        this.handle.stop();
    }

    @Override
    public void tick() {
        this.handle.tick();
    }

    @Override
    public GoalKey<T> getKey() {
        return this.key;
    }

    @Override
    public EnumSet<GoalType> getTypes() {
        return this.types;
    }

    public String toString() {
        return this.key.toString();
    }
}

