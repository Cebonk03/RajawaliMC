/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import net.minecraft.server.packs.resources.SimpleReloadInstance;

final class SimpleReloadInstance$$Lambda
implements Runnable {
    private final SimpleReloadInstance arg$1;
    private final Runnable arg$2;
    private static transient /* synthetic */ String eFqUTLNAot = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleReloadInstance$$Lambda(SimpleReloadInstance simpleReloadInstance, Runnable runnable) {
        this.arg$1 = simpleReloadInstance;
        this.arg$2 = runnable;
    }

    @Override
    public void run() {
        this.arg$1.lambda$prepareTasks$2(this.arg$2);
    }
}

