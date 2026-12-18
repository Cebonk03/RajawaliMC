/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.item.slot.FilteredSlotSource;
import net.minecraft.world.item.slot.SlotSource;

final class FilteredSlotSource$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String rLYutxbOSh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FilteredSlotSource$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new FilteredSlotSource((SlotSource)object, (ItemPredicate)object2);
    }
}

