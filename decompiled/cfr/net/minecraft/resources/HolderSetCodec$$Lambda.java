/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.HolderSetCodec;

final class HolderSetCodec$$Lambda
implements Function {
    private final Pair arg$1;
    private static transient /* synthetic */ String jmSbcQALkP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderSetCodec$$Lambda(Pair pair) {
        this.arg$1 = pair;
    }

    public Object apply(Object object) {
        return HolderSetCodec.lambda$decode$2(this.arg$1, (HolderSet)object);
    }
}

