/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import java.util.function.Function;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.world.level.gamerules.GameRuleMap;

final class TestEnvironmentDefinition$SetGameRules$$Lambda
implements Function {
    private static transient /* synthetic */ String dYXLJIxWDr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TestEnvironmentDefinition$SetGameRules$$Lambda() {
    }

    public Object apply(Object object) {
        return new TestEnvironmentDefinition.SetGameRules((GameRuleMap)object);
    }
}

