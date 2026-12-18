/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.gamerules;

import java.util.function.Consumer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

final class GameRules$$Lambda
implements Consumer {
    private final GameRuleTypeVisitor arg$1;
    private static transient /* synthetic */ String tnNSGQxNnS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GameRules$$Lambda(GameRuleTypeVisitor gameRuleTypeVisitor) {
        this.arg$1 = gameRuleTypeVisitor;
    }

    public void accept(Object object) {
        GameRules.lambda$visitGameRuleTypes$3(this.arg$1, (GameRule)object);
    }
}

