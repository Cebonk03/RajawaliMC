/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.advancements.criterion.ItemDurabilityTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class ItemDurabilityTrigger$TriggerInstance$$Lambda
implements Function4 {
    private static transient /* synthetic */ String SVLCIINqme = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemDurabilityTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new ItemDurabilityTrigger.TriggerInstance((Optional)object, (Optional)object2, (MinMaxBounds.Ints)object3, (MinMaxBounds.Ints)object4);
    }
}

