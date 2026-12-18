/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.world.item.slot.ContentsSlotSource;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;

final class ContentsSlotSource$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String GKxypmKZEM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ContentsSlotSource$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ContentsSlotSource((SlotSource)object, (ContainerComponentManipulator)object2);
    }
}

