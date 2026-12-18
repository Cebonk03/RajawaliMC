/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.DamageSourcePredicate;

final class DamageSourcePredicate$$Lambda
implements Function4 {
    private static transient /* synthetic */ String vwlZqtbWCC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageSourcePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new DamageSourcePredicate((List)object, (Optional)object2, (Optional)object3, (Optional)object4);
    }
}

