/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class InventoryChangeTrigger$TriggerInstance$Slots$$Lambda
implements Function3 {
    private static transient /* synthetic */ String hPgtNuylmj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InventoryChangeTrigger$TriggerInstance$Slots$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new InventoryChangeTrigger.TriggerInstance.Slots((MinMaxBounds.Ints)object, (MinMaxBounds.Ints)object2, (MinMaxBounds.Ints)object3);
    }
}

