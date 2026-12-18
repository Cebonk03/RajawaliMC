/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.console;

import com.google.common.base.Supplier;
import net.minecraft.server.dedicated.DedicatedServer;

final class BrigadierCommandHighlighter$$Lambda
implements Supplier {
    private final DedicatedServer arg$1;
    private static transient /* synthetic */ String AoLmpSqEnm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BrigadierCommandHighlighter$$Lambda(DedicatedServer dedicatedServer) {
        this.arg$1 = dedicatedServer;
    }

    @Override
    public Object get() {
        return this.arg$1.createCommandSourceStack();
    }
}

