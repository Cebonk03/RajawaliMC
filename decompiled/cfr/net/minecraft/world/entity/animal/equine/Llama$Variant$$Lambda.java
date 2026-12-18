/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.equine;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.equine.Llama;

final class Llama$Variant$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String RzUzXQKscS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Llama$Variant$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Llama.Variant)object).getId();
    }
}

