/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.grower;

import java.util.Map;
import java.util.function.Function;

final class TreeGrower$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String SnCspnoWLz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TreeGrower$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return this.arg$1.get((String)object);
    }
}

