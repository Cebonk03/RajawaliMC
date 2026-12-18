/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import java.util.function.Function;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;

final class TestEnvironmentDefinition$Weather$$Lambda
implements Function {
    private static transient /* synthetic */ String TziVkPwcXN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TestEnvironmentDefinition$Weather$$Lambda() {
    }

    public Object apply(Object object) {
        return new TestEnvironmentDefinition.Weather((TestEnvironmentDefinition.Weather.Type)object);
    }
}

