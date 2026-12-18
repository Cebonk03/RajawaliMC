/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.functions.LimitCount;

final class LimitCount$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String wXJNmzbnmH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LimitCount$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LimitCount((List)object, (IntRange)object2);
    }
}

