/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.api;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.MethodInfo;

final class MethodInfo$$Lambda
implements Function3 {
    private static transient /* synthetic */ String yWvnHrwmtF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MethodInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new MethodInfo((String)object, (Optional)object2, (Optional)object3);
    }
}

