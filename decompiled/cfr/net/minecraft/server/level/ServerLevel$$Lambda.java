/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;

final class ServerLevel$$Lambda
implements Consumer {
    private final ServerLevel arg$1;
    private final TickRateManager arg$2;
    private static transient /* synthetic */ String jOOCWETNCU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerLevel$$Lambda(ServerLevel serverLevel, TickRateManager tickRateManager) {
        this.arg$1 = serverLevel;
        this.arg$2 = tickRateManager;
    }

    public void accept(Object object) {
        this.arg$1.lambda$tick$4(this.arg$2, (Entity)object);
    }
}

