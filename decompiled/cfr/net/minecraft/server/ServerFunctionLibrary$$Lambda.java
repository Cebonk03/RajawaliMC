/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerFunctionLibrary;

final class ServerFunctionLibrary$$Lambda
implements BiConsumer {
    private final ImmutableMap.Builder arg$1;
    private static transient /* synthetic */ String kWOBvrdcTc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerFunctionLibrary$$Lambda(ImmutableMap.Builder builder) {
        this.arg$1 = builder;
    }

    public void accept(Object object, Object object2) {
        ServerFunctionLibrary.lambda$reload$7(this.arg$1, (Identifier)object, (CompletableFuture)object2);
    }
}

