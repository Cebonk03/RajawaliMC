/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.Function;
import net.minecraft.util.StringRepresentable;

final class StringRepresentable$$Lambda
implements Function {
    private static transient /* synthetic */ String SBgPwIWlJZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StringRepresentable$$Lambda() {
    }

    public Object apply(Object object) {
        return ((StringRepresentable)object).getSerializedName();
    }
}

