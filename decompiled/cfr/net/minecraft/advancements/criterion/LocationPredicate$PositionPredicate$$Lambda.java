/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class LocationPredicate$PositionPredicate$$Lambda
implements Function3 {
    private static transient /* synthetic */ String RkhkUupEVj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LocationPredicate$PositionPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new LocationPredicate.PositionPredicate((MinMaxBounds.Doubles)object, (MinMaxBounds.Doubles)object2, (MinMaxBounds.Doubles)object3);
    }
}

