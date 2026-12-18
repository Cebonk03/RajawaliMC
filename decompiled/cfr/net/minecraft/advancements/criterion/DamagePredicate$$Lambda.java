/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.advancements.criterion.DamagePredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class DamagePredicate$$Lambda
implements Function5 {
    private static transient /* synthetic */ String sHxUoGMgxY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamagePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DamagePredicate((MinMaxBounds.Doubles)object, (MinMaxBounds.Doubles)object2, (Optional)object3, (Optional)object4, (Optional)object5);
    }
}

