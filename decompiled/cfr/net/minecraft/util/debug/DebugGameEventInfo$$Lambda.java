/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.util.debug.DebugGameEventInfo;
import net.minecraft.world.phys.Vec3;

final class DebugGameEventInfo$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String GBvIxMTsnV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugGameEventInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DebugGameEventInfo((Holder)object, (Vec3)object2);
    }
}

