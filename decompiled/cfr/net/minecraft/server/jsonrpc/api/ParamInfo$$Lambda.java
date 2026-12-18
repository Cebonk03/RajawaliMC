/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.api;

import com.mojang.datafixers.util.Function3;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import net.minecraft.server.jsonrpc.api.Schema;

final class ParamInfo$$Lambda
implements Function3 {
    private static transient /* synthetic */ String tLcVJpufzl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ParamInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ParamInfo((String)object, (Schema)object2, (Boolean)object3);
    }
}

