/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.internalapi;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.internalapi.MinecraftExecutorService;

public class MinecraftExecutorServiceImpl
implements MinecraftExecutorService {
    private final DedicatedServer server;
    private static transient /* synthetic */ String DpNBlAAEJm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MinecraftExecutorServiceImpl(DedicatedServer server) {
        this.server = server;
    }

    @Override
    public <V> CompletableFuture<V> submit(Supplier<V> supplier) {
        return this.server.submit(supplier);
    }

    @Override
    public CompletableFuture<Void> submit(Runnable task) {
        return this.server.submit(task);
    }
}

