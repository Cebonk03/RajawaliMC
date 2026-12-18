/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.ConstructBeaconTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class ConstructBeaconTrigger$TriggerInstance$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String jivkrRbGPC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConstructBeaconTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ConstructBeaconTrigger.TriggerInstance((Optional)object, (MinMaxBounds.Ints)object2);
    }
}

