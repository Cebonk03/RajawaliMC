/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.rabbit;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.rabbit.Rabbit;

final class Rabbit$Variant$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String rmxYTOCPUe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Rabbit$Variant$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Rabbit.Variant)object).id();
    }
}

