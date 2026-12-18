/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.timers;

import java.util.function.Function;
import net.minecraft.world.level.timers.TimerCallback;

final class TimerCallbacks$$Lambda
implements Function {
    private static transient /* synthetic */ String wiKjGYzmeF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TimerCallbacks$$Lambda() {
    }

    public Object apply(Object object) {
        return ((TimerCallback)object).codec();
    }
}

