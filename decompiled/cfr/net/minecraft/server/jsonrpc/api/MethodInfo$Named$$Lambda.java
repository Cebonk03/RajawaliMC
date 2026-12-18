/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.jsonrpc.api.MethodInfo;

final class MethodInfo$Named$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String sIRGevVvKv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MethodInfo$Named$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MethodInfo.Named((Identifier)object, (MethodInfo)object2);
    }
}

