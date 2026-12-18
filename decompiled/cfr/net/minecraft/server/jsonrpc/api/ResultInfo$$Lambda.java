/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import net.minecraft.server.jsonrpc.api.Schema;

final class ResultInfo$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String LfDiFCIjSq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResultInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ResultInfo((String)object, (Schema)object2);
    }
}

