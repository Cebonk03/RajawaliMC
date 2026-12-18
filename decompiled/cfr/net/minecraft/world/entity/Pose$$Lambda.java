/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.Pose;

final class Pose$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String FQUiPKnZLD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Pose$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Pose)object).id();
    }
}

