/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import net.minecraft.server.ServerLinks;

final class ServerLinks$UntrustedEntry$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String hyGVTBeRCO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerLinks$UntrustedEntry$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ServerLinks.UntrustedEntry((Either)object, (String)object2);
    }
}

