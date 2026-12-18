/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.nbt.NbtOps;

final class NbtOps$1$$Lambda
implements Function {
    private final NbtOps.1 arg$1;
    private static transient /* synthetic */ String xTxOocXcgb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtOps$1$$Lambda(NbtOps.1 var1_1) {
        this.arg$1 = var1_1;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$entries$0((Map.Entry)object);
    }
}

