/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import java.util.function.Function;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.world.level.gamerules.GameRule;

final class GameRulesService$GameRuleUpdate$$Lambda
implements Function {
    private static transient /* synthetic */ String gqGLRgdpXs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GameRulesService$GameRuleUpdate$$Lambda() {
    }

    public Object apply(Object object) {
        return GameRulesService.GameRuleUpdate.getValueCodec((GameRule)object);
    }
}

