// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.tick;

import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Set;

public abstract class AbstractTickReporter implements TickReporter
{
    private final Set<Callback> tasks;
    
    public AbstractTickReporter() {
        this.tasks = new CopyOnWriteArraySet<Callback>();
    }
    
    protected void onTick(final double duration) {
        for (final Callback r : this.tasks) {
            r.onTick(duration);
        }
    }
    
    @Override
    public void addCallback(final Callback runnable) {
        this.tasks.add(runnable);
    }
    
    @Override
    public void removeCallback(final Callback runnable) {
        this.tasks.remove(runnable);
    }
}
