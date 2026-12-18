/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.server.jsonrpc.methods.IpBanlistService;

final class IpBanlistService$IpBanDto$$Lambda
implements Function4 {
    private static transient /* synthetic */ String DLGDykxaco = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IpBanlistService$IpBanDto$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new IpBanlistService.IpBanDto((String)object, (Optional)object2, (Optional)object3, (Optional)object4);
    }
}

