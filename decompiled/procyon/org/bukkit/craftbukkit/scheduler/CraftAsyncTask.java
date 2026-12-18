// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scheduler;

import java.util.Iterator;
import java.util.logging.Level;
import org.bukkit.plugin.Plugin;
import java.util.Map;
import org.bukkit.scheduler.BukkitWorker;
import java.util.LinkedList;

class CraftAsyncTask extends CraftTask
{
    private final LinkedList<BukkitWorker> workers;
    private final Map<Integer, CraftTask> runners;
    
    CraftAsyncTask(final Map<Integer, CraftTask> runners, final Plugin plugin, final Object task, final int id, final long delay) {
        super(plugin, task, id, delay);
        this.workers = new LinkedList<BukkitWorker>();
        this.runners = runners;
    }
    
    @Override
    public boolean isSync() {
        return false;
    }
    
    @Override
    public void run() {
        final Thread thread = Thread.currentThread();
        final String nameBefore = thread.getName();
        thread.setName(nameBefore + " - " + this.getOwner().getName());
        try {
            synchronized (this.workers) {
                if (this.getPeriod() == -2L) {
                    return;
                }
                this.workers.add(new BukkitWorker() {
                    @Override
                    public Thread getThread() {
                        return thread;
                    }
                    
                    @Override
                    public int getTaskId() {
                        return CraftAsyncTask.this.getTaskId();
                    }
                    
                    @Override
                    public Plugin getOwner() {
                        return CraftAsyncTask.this.getOwner();
                    }
                });
            }
            Throwable thrown = null;
            try {
                super.run();
            }
            catch (final Throwable t) {
                thrown = t;
                this.getOwner().getLogger().log(Level.WARNING, String.format("Plugin %s generated an exception while executing task %s", this.getOwner().getDescription().getFullName(), this.getTaskId()), thrown);
                synchronized (this.workers) {
                    try {
                        final Iterator<BukkitWorker> workers = this.workers.iterator();
                        boolean removed = false;
                        while (workers.hasNext()) {
                            if (workers.next().getThread() == thread) {
                                workers.remove();
                                removed = true;
                                break;
                            }
                        }
                        if (!removed) {
                            throw new IllegalStateException(String.format("Unable to remove worker %s on task %s for %s", thread.getName(), this.getTaskId(), this.getOwner().getDescription().getFullName()), thrown);
                        }
                    }
                    finally {
                        if (this.getPeriod() < 0L && this.workers.isEmpty()) {
                            this.runners.remove(this.getTaskId());
                        }
                    }
                }
            }
            finally {
                synchronized (this.workers) {
                    try {
                        final Iterator<BukkitWorker> workers2 = this.workers.iterator();
                        boolean removed2 = false;
                        while (workers2.hasNext()) {
                            if (workers2.next().getThread() == thread) {
                                workers2.remove();
                                removed2 = true;
                                break;
                            }
                        }
                        if (!removed2) {
                            throw new IllegalStateException(String.format("Unable to remove worker %s on task %s for %s", thread.getName(), this.getTaskId(), this.getOwner().getDescription().getFullName()), thrown);
                        }
                    }
                    finally {
                        if (this.getPeriod() < 0L && this.workers.isEmpty()) {
                            this.runners.remove(this.getTaskId());
                        }
                    }
                }
            }
        }
        finally {
            thread.setName(nameBefore);
        }
    }
    
    LinkedList<BukkitWorker> getWorkers() {
        return this.workers;
    }
    
    @Override
    boolean cancel0() {
        synchronized (this.workers) {
            this.setPeriod(-2L);
            if (this.workers.isEmpty()) {
                this.runners.remove(this.getTaskId());
            }
        }
        return true;
    }
}
