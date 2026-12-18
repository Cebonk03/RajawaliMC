/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.methods.PlayerService;

final class PlayerService$KickDto$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String VCAdpTxvgs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerService$KickDto$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PlayerService.KickDto((PlayerDto)object, (Optional)object2);
    }
}

