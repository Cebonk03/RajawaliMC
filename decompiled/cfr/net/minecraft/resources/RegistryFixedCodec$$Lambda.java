/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryFixedCodec;

final class RegistryFixedCodec$$Lambda
implements Function {
    private final Pair arg$1;
    private static transient /* synthetic */ String rGhFUlFGVj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryFixedCodec$$Lambda(Pair pair) {
        this.arg$1 = pair;
    }

    public Object apply(Object object) {
        return RegistryFixedCodec.lambda$decode$7(this.arg$1, (Holder.Reference)object);
    }
}

