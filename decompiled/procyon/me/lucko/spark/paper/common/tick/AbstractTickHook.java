// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.tick;

import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Set;

public abstract class AbstractTickHook implements TickHook
{
    private final Set<Callback> tasks;
    private int tick;
    
    public AbstractTickHook() {
        this.tasks = new CopyOnWriteArraySet<Callback>();
        this.tick = 0;
    }
    
    protected void onTick() {
        for (final Callback r : this.tasks) {
            r.onTick(this.tick);
        }
        ++this.tick;
    }
    
    @Override
    public int getCurrentTick() {
        return this.tick;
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
