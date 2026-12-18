/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import java.util.concurrent.ThreadFactory;
import net.minecraft.server.network.ServerTextFilter;

final class ServerTextFilter$$Lambda
implements ThreadFactory {
    private static transient /* synthetic */ String InjXDzWTdS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerTextFilter$$Lambda() {
    }

    @Override
    public Thread newThread(Runnable runnable) {
        return ServerTextFilter.lambda$static$0(runnable);
    }
}

