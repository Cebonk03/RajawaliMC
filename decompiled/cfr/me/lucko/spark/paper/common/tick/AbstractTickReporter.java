/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.tick;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import me.lucko.spark.paper.common.tick.TickReporter;

public abstract class AbstractTickReporter
implements TickReporter {
    private final Set<TickReporter.Callback> tasks = new CopyOnWriteArraySet<TickReporter.Callback>();

    protected void onTick(double duration) {
        for (TickReporter.Callback r : this.tasks) {
            r.onTick(duration);
        }
    }

    @Override
    public void addCallback(TickReporter.Callback runnable) {
        this.tasks.add(runnable);
    }

    @Override
    public void removeCallback(TickReporter.Callback runnable) {
        this.tasks.remove(runnable);
    }
}

