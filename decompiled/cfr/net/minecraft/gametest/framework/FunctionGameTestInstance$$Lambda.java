/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import java.util.function.BiFunction;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.ResourceKey;

final class FunctionGameTestInstance$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String UGTBcphfYn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FunctionGameTestInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new FunctionGameTestInstance((ResourceKey)object, (TestData)object2);
    }
}

