// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.logging;

import java.util.HashMap;
import javax.annotation.Nullable;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.BlockingQueue;
import java.util.Map;

public class LogQueues
{
    private static final Map<String, BlockingQueue<String>> QUEUES;
    private static final ReentrantReadWriteLock QUEUE_LOCK;
    
    public static BlockingQueue<String> getOrCreateQueue(final String target) {
        try {
            LogQueues.QUEUE_LOCK.readLock().lock();
            final BlockingQueue<String> queue = LogQueues.QUEUES.get(target);
            if (queue != null) {
                return queue;
            }
        }
        finally {
            LogQueues.QUEUE_LOCK.readLock().unlock();
        }
        try {
            LogQueues.QUEUE_LOCK.writeLock().lock();
            return LogQueues.QUEUES.computeIfAbsent(target, k -> new LinkedBlockingQueue());
        }
        finally {
            LogQueues.QUEUE_LOCK.writeLock().unlock();
        }
    }
    
    @Nullable
    public static String getNextLogEvent(final String queueName) {
        LogQueues.QUEUE_LOCK.readLock().lock();
        final BlockingQueue<String> queue = LogQueues.QUEUES.get(queueName);
        LogQueues.QUEUE_LOCK.readLock().unlock();
        if (queue != null) {
            try {
                return queue.take();
            }
            catch (final InterruptedException ex) {}
        }
        return null;
    }
    
    static {
        QUEUES = new HashMap<String, BlockingQueue<String>>();
        QUEUE_LOCK = new ReentrantReadWriteLock();
    }
}
