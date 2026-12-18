/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.core.RegistrationInfo;

final class Registry$$Lambda
implements Function {
    private static transient /* synthetic */ String SxzOQcIrwg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Registry$$Lambda() {
    }

    public Object apply(Object object) {
        return ((RegistrationInfo)object).lifecycle();
    }
}

