/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.SimpleReloadInstance;

final class SimpleReloadInstance$StateFactory$$Lambda
implements SimpleReloadInstance.StateFactory {
    private static transient /* synthetic */ String URGbNjYGLl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleReloadInstance$StateFactory$$Lambda() {
    }

    public CompletableFuture create(PreparableReloadListener.SharedState sharedState, PreparableReloadListener.PreparationBarrier preparationBarrier, PreparableReloadListener preparableReloadListener, Executor executor, Executor executor2) {
        return SimpleReloadInstance.StateFactory.lambda$static$0(sharedState, preparationBarrier, preparableReloadListener, executor, executor2);
    }
}

