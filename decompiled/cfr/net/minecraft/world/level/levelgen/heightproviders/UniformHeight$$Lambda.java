/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;

final class UniformHeight$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String oyGJmRhtSz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UniformHeight$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new UniformHeight((VerticalAnchor)object, (VerticalAnchor)object2);
    }
}

