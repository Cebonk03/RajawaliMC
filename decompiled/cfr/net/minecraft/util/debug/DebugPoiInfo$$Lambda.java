/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.debug.DebugPoiInfo;

final class DebugPoiInfo$$Lambda
implements Function3 {
    private static transient /* synthetic */ String mAZmNXdoxw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugPoiInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new DebugPoiInfo((BlockPos)object, (Holder)object2, (Integer)object3);
    }
}

