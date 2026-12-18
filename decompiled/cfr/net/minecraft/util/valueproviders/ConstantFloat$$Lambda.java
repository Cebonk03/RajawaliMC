/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.valueproviders;

import java.util.function.Function;
import net.minecraft.util.valueproviders.ConstantFloat;

final class ConstantFloat$$Lambda
implements Function {
    private static transient /* synthetic */ String yXJxdLevwq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConstantFloat$$Lambda() {
    }

    public Object apply(Object object) {
        return Float.valueOf(((ConstantFloat)object).getValue());
    }
}

