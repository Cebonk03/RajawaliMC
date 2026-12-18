/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scheduler;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.craftbukkit.scheduler.CraftTask;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitWorker;

class CraftAsyncTask
extends CraftTask {
    private final LinkedList<BukkitWorker> workers = new LinkedList();
    private final Map<Integer, CraftTask> runners;
    private static transient /* synthetic */ String cyegxsnzyX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftAsyncTask(Map<Integer, CraftTask> runners, Plugin plugin, Object task, int id, long delay) {
        super(plugin, task, id, delay);
        this.runners = runners;
    }

    @Override
    public boolean isSync() {
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        block41: {
            final Thread thread = Thread.currentThread();
            String nameBefore = thread.getName();
            thread.setName(nameBefore + " - " + this.getOwner().getName());
            try {
                LinkedList<BukkitWorker> linkedList;
                LinkedList<BukkitWorker> linkedList2 = this.workers;
                synchronized (linkedList2) {
                    block39: {
                        if (this.getPeriod() != -2L) break block39;
                        return;
                    }
                    this.workers.add(new BukkitWorker(){
                        private static transient /* synthetic */ String xhLdzUnKDS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
                    linkedList = this.workers;
                }
                catch (Throwable t) {
                    LinkedList<BukkitWorker> linkedList3;
                    try {
                        thrown = t;
                        this.getOwner().getLogger().log(Level.WARNING, String.format("Plugin %s generated an exception while executing task %s", this.getOwner().getDescription().getFullName(), this.getTaskId()), thrown);
                        linkedList3 = this.workers;
                    }
                    catch (Throwable throwable) {
                        LinkedList<BukkitWorker> linkedList4 = this.workers;
                        synchronized (linkedList4) {
                            try {
                                Iterator workers = this.workers.iterator();
                                boolean removed = false;
                                while (workers.hasNext()) {
                                    if (((BukkitWorker)workers.next()).getThread() != thread) continue;
                                    workers.remove();
                                    removed = true;
                                    break;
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
                        throw throwable;
                    }
                    synchronized (linkedList3) {
                        try {
                            Iterator workers = this.workers.iterator();
                            boolean removed = false;
                            while (workers.hasNext()) {
                                if (((BukkitWorker)workers.next()).getThread() != thread) continue;
                                workers.remove();
                                removed = true;
                                break;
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
                        break block41;
                    }
                }
                synchronized (linkedList) {
                    try {
                        Iterator workers = this.workers.iterator();
                        boolean removed = false;
                        while (workers.hasNext()) {
                            if (((BukkitWorker)workers.next()).getThread() != thread) continue;
                            workers.remove();
                            removed = true;
                            break;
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
                thread.setName(nameBefore);
            }
        }
    }

    LinkedList<BukkitWorker> getWorkers() {
        return this.workers;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    boolean cancel0() {
        LinkedList<BukkitWorker> linkedList = this.workers;
        synchronized (linkedList) {
            this.setPeriod(-2L);
            if (this.workers.isEmpty()) {
                this.runners.remove(this.getTaskId());
            }
        }
        return true;
    }
}

