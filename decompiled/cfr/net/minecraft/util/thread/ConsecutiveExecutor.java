/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.thread;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.minecraft.util.thread.AbstractConsecutiveExecutor;
import net.minecraft.util.thread.StrictQueue;

public class ConsecutiveExecutor
extends AbstractConsecutiveExecutor<Runnable> {
    private static transient /* synthetic */ String mNdckkNtWu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConsecutiveExecutor(Executor executor, String name) {
        super(new StrictQueue.QueueStrictQueue(new ConcurrentLinkedQueue<Runnable>()), executor, name);
    }

    @Override
    public Runnable wrapRunnable(Runnable runnable) {
        return runnable;
    }
}

