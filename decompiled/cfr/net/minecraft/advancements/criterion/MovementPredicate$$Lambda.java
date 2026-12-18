/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.MovementPredicate;

final class MovementPredicate$$Lambda
implements Function7 {
    private static transient /* synthetic */ String DfCbajCUvo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MovementPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7) {
        return new MovementPredicate((MinMaxBounds.Doubles)object, (MinMaxBounds.Doubles)object2, (MinMaxBounds.Doubles)object3, (MinMaxBounds.Doubles)object4, (MinMaxBounds.Doubles)object5, (MinMaxBounds.Doubles)object6, (MinMaxBounds.Doubles)object7);
    }
}

