/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.advancements.criterion.EntityPredicate;

final class EntityPredicate$LocationWrapper$$Lambda
implements Function3 {
    private static transient /* synthetic */ String dtjxiqMiSM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityPredicate$LocationWrapper$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new EntityPredicate.LocationWrapper((Optional)object, (Optional)object2, (Optional)object3);
    }
}

