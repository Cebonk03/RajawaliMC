/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.google.common.collect.BiMap;
import java.util.function.Function;

final class ExtraCodecs$LateBoundIdMapper$$Lambda
implements Function {
    private final BiMap arg$1;
    private static transient /* synthetic */ String FwukaJxCkv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExtraCodecs$LateBoundIdMapper$$Lambda(BiMap biMap) {
        this.arg$1 = biMap;
    }

    public Object apply(Object object) {
        return this.arg$1.get(object);
    }
}

