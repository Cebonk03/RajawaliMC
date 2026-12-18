/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.VeryBiasedToBottomHeight;

final class VeryBiasedToBottomHeight$$Lambda
implements Function3 {
    private static transient /* synthetic */ String lRFAzzWAHC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VeryBiasedToBottomHeight$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new VeryBiasedToBottomHeight((VerticalAnchor)object, (VerticalAnchor)object2, (Integer)object3);
    }
}

