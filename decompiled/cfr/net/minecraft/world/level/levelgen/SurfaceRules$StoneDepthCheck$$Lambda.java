/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function4;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

final class SurfaceRules$StoneDepthCheck$$Lambda
implements Function4 {
    private static transient /* synthetic */ String ryWOUQiFnt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SurfaceRules$StoneDepthCheck$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new SurfaceRules.StoneDepthCheck((Integer)object, (Boolean)object2, (Integer)object3, (CaveSurface)object4);
    }
}

