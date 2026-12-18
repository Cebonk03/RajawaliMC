/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.item.slot.RangeSlotSource;
import net.minecraft.world.level.storage.loot.LootContextArg;

final class RangeSlotSource$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String FAkytEWTgn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RangeSlotSource$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RangeSlotSource((LootContextArg)object, (SlotRange)object2);
    }
}

