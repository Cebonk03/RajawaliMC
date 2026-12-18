/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.predicates.WrittenBookPredicate;

final class WrittenBookPredicate$$Lambda
implements Function5 {
    private static transient /* synthetic */ String URceFylDCw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WrittenBookPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new WrittenBookPredicate((Optional)object, (Optional)object2, (Optional)object3, (MinMaxBounds.Ints)object4, (Optional)object5);
    }
}

