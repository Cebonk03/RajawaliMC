/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import java.util.function.Function;
import net.minecraft.world.entity.EquipmentTable;

final class EquipmentTable$$Lambda
implements Function {
    private static transient /* synthetic */ String gWgSHdiLFA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EquipmentTable$$Lambda() {
    }

    public Object apply(Object object) {
        return EquipmentTable.createForAllSlots(((Float)object).floatValue());
    }
}

