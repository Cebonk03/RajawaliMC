/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.util.debug.DebugPathInfo;
import net.minecraft.world.level.pathfinder.Path;

final class DebugPathInfo$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String PTxAMLpbWP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugPathInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DebugPathInfo((Path)object, ((Float)object2).floatValue());
    }
}

