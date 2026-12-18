/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.world.item.slot.LimitSlotSource;
import net.minecraft.world.item.slot.SlotSource;

final class LimitSlotSource$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String DDZCSMQHKl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LimitSlotSource$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LimitSlotSource((SlotSource)object, (Integer)object2);
    }
}

