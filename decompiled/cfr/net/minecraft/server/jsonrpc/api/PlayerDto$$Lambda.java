/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.api;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.jsonrpc.api.PlayerDto;

final class PlayerDto$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String VBMYUsiSNO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerDto$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PlayerDto((Optional)object, (Optional)object2);
    }
}

