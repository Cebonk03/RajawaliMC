/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.methods.BanlistService;

final class BanlistService$UserBanDto$$Lambda
implements Function4 {
    private static transient /* synthetic */ String SFYbIavdyY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BanlistService$UserBanDto$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BanlistService.UserBanDto((PlayerDto)object, (Optional)object2, (Optional)object3, (Optional)object4);
    }
}

