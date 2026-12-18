/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.ticks;

import java.util.function.BiConsumer;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;

final class LevelTicks$$Lambda
implements BiConsumer {
    private final LevelTicks arg$1;
    private static transient /* synthetic */ String UwlYLLqKDB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelTicks$$Lambda(LevelTicks levelTicks) {
        this.arg$1 = levelTicks;
    }

    public void accept(Object object, Object object2) {
        this.arg$1.lambda$new$2((LevelChunkTicks)object, (ScheduledTick)object2);
    }
}

