/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;

final class AutosavePeriod$$Lambda
implements Supplier {
    private static transient /* synthetic */ String JnYatKSGnO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AutosavePeriod$$Lambda() {
    }

    public Object get() {
        return MinecraftServer.getServer();
    }
}

