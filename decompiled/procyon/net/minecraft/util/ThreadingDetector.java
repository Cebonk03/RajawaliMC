// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.Arrays;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.ReportedException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.Semaphore;
import org.slf4j.Logger;

public class ThreadingDetector
{
    private static final Logger LOGGER;
    private final String name;
    private final Semaphore lock;
    private final Lock stackTraceLock;
    private volatile Thread threadThatFailedToAcquire;
    private volatile ReportedException fullException;
    
    public ThreadingDetector(final String name) {
        this.lock = new Semaphore(1);
        this.stackTraceLock = new ReentrantLock();
        this.name = name;
    }
    
    public void checkAndLock() {
        boolean flag = false;
        try {
            this.stackTraceLock.lock();
            if (!this.lock.tryAcquire()) {
                this.threadThatFailedToAcquire = Thread.currentThread();
                flag = true;
                this.stackTraceLock.unlock();
                try {
                    this.lock.acquire();
                }
                catch (final InterruptedException var6) {
                    Thread.currentThread().interrupt();
                }
                throw this.fullException;
            }
        }
        finally {
            if (!flag) {
                this.stackTraceLock.unlock();
            }
        }
    }
    
    public void checkAndUnlock() {
        try {
            this.stackTraceLock.lock();
            final Thread thread = this.threadThatFailedToAcquire;
            if (thread != null) {
                final ReportedException reportedException = makeThreadingException(this.name, thread);
                this.fullException = reportedException;
                this.lock.release();
                throw reportedException;
            }
            this.lock.release();
        }
        finally {
            this.stackTraceLock.unlock();
        }
    }
    
    public static ReportedException makeThreadingException(final String accessed, final Thread thread) {
        final String string = Stream.of(new Thread[] { Thread.currentThread(), thread }).filter(Objects::nonNull).map((Function<? super Thread, ?>)ThreadingDetector::stackTrace).collect((Collector<? super Object, ?, String>)Collectors.joining("\n"));
        final String string2 = "Accessing " + accessed + " from multiple threads";
        final CrashReport crashReport = new CrashReport(string2, new IllegalStateException(string2));
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Thread dumps");
        crashReportCategory.setDetail("Thread dumps", string);
        ThreadingDetector.LOGGER.error("Thread dumps: \n{}", string);
        return new ReportedException(crashReport);
    }
    
    private static String stackTrace(final Thread thread) {
        return thread.getName() + ": \n\tat " + (String)Arrays.stream(thread.getStackTrace()).map((Function<? super StackTraceElement, ?>)Object::toString).collect((Collector<? super Object, ?, String>)Collectors.joining("\n\tat "));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
