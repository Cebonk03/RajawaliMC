/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

final class SurfaceRules$VerticalGradientConditionSource$$Lambda
implements Function3 {
    private static transient /* synthetic */ String QWqcqxCZpB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SurfaceRules$VerticalGradientConditionSource$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SurfaceRules.VerticalGradientConditionSource((Identifier)object, (VerticalAnchor)object2, (VerticalAnchor)object3);
    }
}

