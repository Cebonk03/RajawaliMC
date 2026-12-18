/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.util.function.Consumer;
import net.minecraft.server.packs.PackResources;

final class MultiPackResourceManager$$Lambda
implements Consumer {
    private static transient /* synthetic */ String vBKikLLxvj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MultiPackResourceManager$$Lambda() {
    }

    public void accept(Object object) {
        ((PackResources)object).close();
    }
}

