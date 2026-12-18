/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.world.level.block.Block;

final class DebugHiveInfo$$Lambda
implements Function4 {
    private static transient /* synthetic */ String mXncTfIZZR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugHiveInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new DebugHiveInfo((Block)object, (Integer)object2, (Integer)object3, (Boolean)object4);
    }
}

