/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function5;
import net.minecraft.advancements.criterion.DistancePredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class DistancePredicate$$Lambda
implements Function5 {
    private static transient /* synthetic */ String UcQpffRtBc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DistancePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DistancePredicate((MinMaxBounds.Doubles)object, (MinMaxBounds.Doubles)object2, (MinMaxBounds.Doubles)object3, (MinMaxBounds.Doubles)object4, (MinMaxBounds.Doubles)object5);
    }
}

