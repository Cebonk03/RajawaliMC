/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;

final class ExtraCodecs$4$$Lambda
implements Function {
    private final DataResult arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String MgZLMlMIAJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExtraCodecs$4$$Lambda(DataResult dataResult, Function function) {
        this.arg$1 = dataResult;
        this.arg$2 = function;
    }

    public Object apply(Object object) {
        return ExtraCodecs.4.lambda$apply$0(this.arg$1, this.arg$2, (Pair)object);
    }
}

