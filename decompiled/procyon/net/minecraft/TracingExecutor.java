// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.concurrent.TimeUnit;
import com.mojang.jtracy.Zone;
import com.mojang.jtracy.TracyClient;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executor;

record TracingExecutor(ExecutorService service) implements Executor {
    public Executor forName(final String name) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            return task -> this.service.execute(() -> {
                final Thread thread = Thread.currentThread();
                final String name2 = thread.getName();
                thread.setName(name);
                try (final Zone zone = TracyClient.beginZone(name, SharedConstants.IS_RUNNING_IN_IDE)) {
                    task.run();
                }
                finally {
                    thread.setName(name2);
                }
            });
        }
        return TracyClient.isAvailable() ? (runnable -> this.service.execute(() -> {
            try (final Zone zone2 = TracyClient.beginZone(name, SharedConstants.IS_RUNNING_IN_IDE)) {
                runnable.run();
            }
        })) : this.service;
    }
    
    @Override
    public void execute(final Runnable task) {
        this.service.execute(wrapUnnamed(task));
    }
    
    public void shutdownAndAwait(final long timeout, final TimeUnit unit) {
        this.service.shutdown();
        boolean flag;
        try {
            flag = this.service.awaitTermination(timeout, unit);
        }
        catch (final InterruptedException var6) {
            flag = false;
        }
        if (!flag) {
            this.service.shutdownNow();
        }
    }
    
    private static Runnable wrapUnnamed(final Runnable task) {
        return TracyClient.isAvailable() ? (() -> {
            try (final Zone zone = TracyClient.beginZone("task", SharedConstants.IS_RUNNING_IN_IDE)) {
                task.run();
            }
        }) : task;
    }
}
