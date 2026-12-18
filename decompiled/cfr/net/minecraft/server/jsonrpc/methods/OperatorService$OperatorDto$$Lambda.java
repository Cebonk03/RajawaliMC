/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.methods.OperatorService;

final class OperatorService$OperatorDto$$Lambda
implements Function3 {
    private static transient /* synthetic */ String nIUVGTtCzU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OperatorService$OperatorDto$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new OperatorService.OperatorDto((PlayerDto)object, (Optional)object2, (Optional)object3);
    }
}

