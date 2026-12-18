/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.function.ToIntFunction;
import net.minecraft.world.Difficulty;

final class Difficulty$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String TrioSVRtyO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Difficulty$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Difficulty)object).getId();
    }
}

