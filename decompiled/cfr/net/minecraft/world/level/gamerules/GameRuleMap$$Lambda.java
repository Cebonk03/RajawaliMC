/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.gamerules;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.function.Consumer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleMap;

final class GameRuleMap$$Lambda
implements Consumer {
    private final Reference2ObjectOpenHashMap arg$1;
    private static transient /* synthetic */ String ZrLKFOeEqT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GameRuleMap$$Lambda(Reference2ObjectOpenHashMap reference2ObjectOpenHashMap) {
        this.arg$1 = reference2ObjectOpenHashMap;
    }

    public void accept(Object object) {
        GameRuleMap.lambda$of$0(this.arg$1, (GameRule)object);
    }
}

