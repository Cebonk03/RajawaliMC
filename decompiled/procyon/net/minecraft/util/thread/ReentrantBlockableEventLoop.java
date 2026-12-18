// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

public abstract class ReentrantBlockableEventLoop<R extends Runnable> extends BlockableEventLoop<R>
{
    private int reentrantCount;
    
    public ReentrantBlockableEventLoop(final String name) {
        super(name);
    }
    
    public boolean scheduleExecutables() {
        return this.runningTask() || super.scheduleExecutables();
    }
    
    protected boolean runningTask() {
        return this.reentrantCount != 0;
    }
    
    public void doRunTask(final R task) {
        ++this.reentrantCount;
        try {
            super.doRunTask(task);
        }
        finally {
            --this.reentrantCount;
        }
    }
}
