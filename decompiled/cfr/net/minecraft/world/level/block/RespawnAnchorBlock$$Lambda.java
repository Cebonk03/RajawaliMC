/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.core.Vec3i;

final class RespawnAnchorBlock$$Lambda
implements Function {
    private static transient /* synthetic */ String kFxNciwxrd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RespawnAnchorBlock$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Vec3i)object).above();
    }
}

