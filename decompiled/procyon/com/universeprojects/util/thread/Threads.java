// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread;

import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.ThreadFactory;
import com.universeprojects.util.thread.pathfinder.factory.PathfinderThreadFactory;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.BlockingQueue;
import net.minecraft.util.Util;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import com.universeprojects.config.UniverseConfig;
import java.util.concurrent.Future;
import java.util.Optional;
import com.universeprojects.util.thread.executor.AsyncExecutor;
import java.util.concurrent.ExecutorService;

public class Threads
{
    public static final ThreadLocal<Boolean> IS_TRACKER_THREAD;
    public static final String TRACKER_THREAD_NAME = "universe-tracker-thread";
    public static final String CHUNK_SENDER_THREAD_NAME = "universe-chunk-sender-thread";
    public static final String INVENTORY_THREAD_NAME = "universe-inventory-thread";
    public static final String PACKET_THREAD_NAME = "universe-packet-thread";
    public static final String COMMAND_THREAD_NAME = "universe-command-thread";
    public static final String MOB_SPAWNING_THREAD_NAME = "universe-mob-spawning-thread";
    public static final String RANDOM_TICK_THREAD_NAME = "universe-random-tick-thread";
    public static final String CHUNK_TICK_THREAD_NAME = "universe-chunk-tick-thread";
    public static final String IO_THREAD_NAME = "universe-io-thread";
    public static final ExecutorService IO_EXECUTOR;
    public static final AsyncExecutor MOB_SPAWN_EXECUTOR;
    public static final ExecutorService PATH_PROCESS_EXECUTOR;
    public static final ExecutorService BUKKIT_SCHEDULER_EXECUTOR;
    public static final ExecutorService CHAT_EXECUTOR;
    public static final ExecutorService TAB_COMPLETE_EXECUTOR;
    public static final ExecutorService COMMAND_SENDING_EXECUTOR;
    
    public static Optional<Future<?>> submit(final ExecutorService executor, final Runnable task, final boolean isAsync) {
        if (!isAsync) {
            task.run();
            return Optional.empty();
        }
        return Optional.of(executor.submit(task));
    }
    
    public static void init() {
    }
    
    public static void start() {
        if (UniverseConfig.enableAsynchronousMobSpawning) {
            Threads.MOB_SPAWN_EXECUTOR.start();
        }
    }
    
    public static void close() {
        Threads.IO_EXECUTOR.shutdown();
        try {
            Threads.IO_EXECUTOR.awaitTermination(60L, TimeUnit.SECONDS);
        }
        catch (final InterruptedException ex) {}
        Threads.MOB_SPAWN_EXECUTOR.shutdown();
        Threads.PATH_PROCESS_EXECUTOR.shutdown();
    }
    
    static {
        IS_TRACKER_THREAD = ThreadLocal.withInitial(() -> false);
        IO_EXECUTOR = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(), new ThreadFactoryBuilder().setPriority(3).setNameFormat("universe-io-thread").setUncaughtExceptionHandler(Util::onThreadException).build(), new ThreadPoolExecutor.DiscardPolicy());
        MOB_SPAWN_EXECUTOR = new AsyncExecutor("universe-mob-spawning-thread");
        PATH_PROCESS_EXECUTOR = new ThreadPoolExecutor(UniverseConfig.asynchronousPathfindingThreads, UniverseConfig.asynchronousPathfindingThreads, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), new ThreadFactoryBuilder().setThreadFactory(new PathfinderThreadFactory()).setPriority(3).build(), (r, executor) -> {});
        BUKKIT_SCHEDULER_EXECUTOR = Executors.newThreadPerTaskExecutor(new ThreadFactoryBuilder().setThreadFactory(Thread.ofVirtual().name("Craft Scheduler Thread - ", 0L).uncaughtExceptionHandler((Thread.UncaughtExceptionHandler)new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).factory()).build());
        CHAT_EXECUTOR = Executors.newThreadPerTaskExecutor(new ThreadFactoryBuilder().setThreadFactory(Thread.ofVirtual().name("Async Chat Thread - ", 0L).uncaughtExceptionHandler((Thread.UncaughtExceptionHandler)new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).factory()).build());
        TAB_COMPLETE_EXECUTOR = Executors.newThreadPerTaskExecutor(new ThreadFactoryBuilder().setThreadFactory(Thread.ofVirtual().name("Async Tab Complete Thread - ", 0L).uncaughtExceptionHandler((Thread.UncaughtExceptionHandler)new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).factory()).build());
        COMMAND_SENDING_EXECUTOR = Executors.newThreadPerTaskExecutor(new ThreadFactoryBuilder().setThreadFactory(Thread.ofVirtual().name("Async Command Sending Thread - ", 0L).uncaughtExceptionHandler((Thread.UncaughtExceptionHandler)new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).factory()).build());
    }
}
