/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.fish;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.fish.Salmon;

final class Salmon$Variant$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String sgGMvAwfPm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Salmon$Variant$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Salmon.Variant)object).id();
    }
}

