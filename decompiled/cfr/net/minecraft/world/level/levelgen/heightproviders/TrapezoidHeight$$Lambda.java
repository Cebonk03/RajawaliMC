/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;

final class TrapezoidHeight$$Lambda
implements Function3 {
    private static transient /* synthetic */ String FaAgXVhdbq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrapezoidHeight$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new TrapezoidHeight((VerticalAnchor)object, (VerticalAnchor)object2, (Integer)object3);
    }
}

