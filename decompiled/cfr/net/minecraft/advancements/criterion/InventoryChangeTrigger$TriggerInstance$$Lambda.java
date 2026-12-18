/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;

final class InventoryChangeTrigger$TriggerInstance$$Lambda
implements Function3 {
    private static transient /* synthetic */ String zTwWqCSZnu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InventoryChangeTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new InventoryChangeTrigger.TriggerInstance((Optional)object, (InventoryChangeTrigger.TriggerInstance.Slots)object2, (List)object3);
    }
}

