/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;

final class SkullBlock$Type$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String sJAHLljVpO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SkullBlock$Type$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return this.arg$1.get((String)object);
    }
}

