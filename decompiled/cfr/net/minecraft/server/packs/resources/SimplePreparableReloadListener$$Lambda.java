/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.util.function.Consumer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;

final class SimplePreparableReloadListener$$Lambda
implements Consumer {
    private final SimplePreparableReloadListener arg$1;
    private final ResourceManager arg$2;
    private static transient /* synthetic */ String hBiJGVkMRd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimplePreparableReloadListener$$Lambda(SimplePreparableReloadListener simplePreparableReloadListener, ResourceManager resourceManager) {
        this.arg$1 = simplePreparableReloadListener;
        this.arg$2 = resourceManager;
    }

    public void accept(Object object) {
        this.arg$1.lambda$reload$1(this.arg$2, object);
    }
}

