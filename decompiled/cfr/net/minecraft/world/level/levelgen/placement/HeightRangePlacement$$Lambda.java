/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;

final class HeightRangePlacement$$Lambda
implements Function {
    private static transient /* synthetic */ String ZlPBoYQazg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HeightRangePlacement$$Lambda() {
    }

    public Object apply(Object object) {
        return new HeightRangePlacement((HeightProvider)object);
    }
}

