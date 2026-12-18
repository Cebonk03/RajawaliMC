/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class ItemPredicate$$Lambda
implements Function3 {
    private static transient /* synthetic */ String vzcFkmQUsT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ItemPredicate((Optional)object, (MinMaxBounds.Ints)object2, (DataComponentMatchers)object3);
    }
}

