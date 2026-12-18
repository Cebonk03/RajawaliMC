// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import java.lang.management.MonitorInfo;
import io.papermc.paper.util.StacktraceDeobfuscator;
import java.lang.management.ThreadInfo;
import java.util.logging.Logger;
import java.lang.management.ManagementFactory;
import io.papermc.paper.FeatureHooks;
import org.bukkit.craftbukkit.CraftServer;
import java.util.logging.Level;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import io.papermc.paper.configuration.GlobalConfiguration;
import ca.spottedleaf.moonrise.common.util.TickThread;

public class WatchdogThread extends TickThread
{
    public static final boolean DISABLE_WATCHDOG;
    private static WatchdogThread instance;
    private long timeoutTime;
    private boolean restart;
    private final long earlyWarningEvery;
    private final long earlyWarningDelay;
    public static volatile boolean hasStarted;
    private long lastEarlyWarning;
    private volatile long lastTick;
    private volatile boolean stopping;
    
    private WatchdogThread(final long timeoutTime, final boolean restart) {
        super("Paper Watchdog Thread");
        this.timeoutTime = timeoutTime;
        this.restart = restart;
        this.earlyWarningEvery = Math.min(GlobalConfiguration.get().watchdog.earlyWarningEvery, timeoutTime);
        this.earlyWarningDelay = Math.min(GlobalConfiguration.get().watchdog.earlyWarningDelay, timeoutTime);
    }
    
    private static long monotonicMillis() {
        return System.nanoTime() / 1000000L;
    }
    
    public static void doStart(int timeoutTime, final boolean restart) {
        if (WatchdogThread.instance == null) {
            if (timeoutTime <= 0) {
                timeoutTime = 300;
            }
            (WatchdogThread.instance = new WatchdogThread(timeoutTime * 1000L, restart)).start();
        }
        else {
            WatchdogThread.instance.timeoutTime = timeoutTime * 1000L;
            WatchdogThread.instance.restart = restart;
        }
    }
    
    public static void tick() {
        WatchdogThread.instance.lastTick = monotonicMillis();
    }
    
    public static void doStop() {
        if (WatchdogThread.instance != null) {
            WatchdogThread.instance.stopping = true;
        }
    }
    
    @Override
    public void run() {
        while (!this.stopping) {
            final Logger logger = Bukkit.getServer().getLogger();
            final long currentTime = monotonicMillis();
            final MinecraftServer server = MinecraftServer.getServer();
            if (this.lastTick != 0L && this.timeoutTime > 0L && WatchdogThread.hasStarted && (!server.isRunning() || (currentTime > this.lastTick + this.earlyWarningEvery && !WatchdogThread.DISABLE_WATCHDOG))) {
                final boolean isLongTimeout = currentTime > this.lastTick + this.timeoutTime || (!server.isRunning() && !server.hasStopped() && currentTime > this.lastTick + 1000L);
                if (!isLongTimeout) {
                    if (this.earlyWarningEvery <= 0L || !WatchdogThread.hasStarted || currentTime < this.lastEarlyWarning + this.earlyWarningEvery) {
                        continue;
                    }
                    if (currentTime < this.lastTick + this.earlyWarningDelay) {
                        continue;
                    }
                }
                if (!isLongTimeout && server.hasStopped()) {
                    continue;
                }
                this.lastEarlyWarning = currentTime;
                if (isLongTimeout) {
                    logger.log(Level.SEVERE, "------------------------------");
                    logger.log(Level.SEVERE, "The server has stopped responding! This is (probably) not a Paper bug.");
                    logger.log(Level.SEVERE, "If you see a plugin in the Server thread dump below, then please report it to that author");
                    logger.log(Level.SEVERE, "\t *Especially* if it looks like HTTP or MySQL operations are occurring");
                    logger.log(Level.SEVERE, "If you see a world save or edit, then it means you did far more than your server can handle at once");
                    logger.log(Level.SEVERE, "\t If this is the case, consider increasing timeout-time in spigot.yml but note that this will replace the crash with LARGE lag spikes");
                    logger.log(Level.SEVERE, "If you are unsure or still think this is a Paper bug, please report this to https://github.com/PaperMC/Paper/issues");
                    logger.log(Level.SEVERE, "Be sure to include ALL relevant console errors and Minecraft crash reports");
                    logger.log(Level.SEVERE, "Paper version: " + Bukkit.getServer().getVersion());
                    if (net.minecraft.world.level.Level.lastPhysicsProblem != null) {
                        logger.log(Level.SEVERE, "------------------------------");
                        logger.log(Level.SEVERE, "During the run of the server, a physics stackoverflow was suppressed");
                        logger.log(Level.SEVERE, "near " + String.valueOf(net.minecraft.world.level.Level.lastPhysicsProblem));
                    }
                    if (CraftServer.excessiveVelEx != null) {
                        logger.log(Level.SEVERE, "------------------------------");
                        logger.log(Level.SEVERE, "During the run of the server, a plugin set an excessive velocity on an entity");
                        logger.log(Level.SEVERE, "This may be the cause of the issue, or it may be entirely unrelated");
                        logger.log(Level.SEVERE, CraftServer.excessiveVelEx.getMessage());
                        final StackTraceElement[] stackTrace = CraftServer.excessiveVelEx.getStackTrace();
                        for (int length = stackTrace.length, i = 0; i < length; ++i) {
                            final StackTraceElement stack = stackTrace[i];
                            logger.log(Level.SEVERE, "\t\t" + String.valueOf(stack));
                        }
                    }
                }
                else {
                    logger.log(Level.SEVERE, "--- DO NOT REPORT THIS TO PAPER - THIS IS NOT A BUG OR A CRASH  - " + Bukkit.getServer().getVersion() + " ---");
                    logger.log(Level.SEVERE, "The server has not responded for " + (currentTime - this.lastTick) / 1000L + " seconds! Creating thread dump");
                }
                logger.log(Level.SEVERE, "------------------------------");
                logger.log(Level.SEVERE, "Server thread dump (Look for plugins here before reporting to Paper!):");
                FeatureHooks.dumpAllChunkLoadInfo(MinecraftServer.getServer(), isLongTimeout);
                dumpThread(ManagementFactory.getThreadMXBean().getThreadInfo(MinecraftServer.getServer().serverThread.threadId(), Integer.MAX_VALUE), logger);
                logger.log(Level.SEVERE, "------------------------------");
                if (isLongTimeout) {
                    logger.log(Level.SEVERE, "Entire Thread Dump:");
                    final ThreadInfo[] dumpAllThreads;
                    final ThreadInfo[] threads = dumpAllThreads = ManagementFactory.getThreadMXBean().dumpAllThreads(true, true);
                    for (final ThreadInfo thread : dumpAllThreads) {
                        dumpThread(thread, logger);
                    }
                }
                else {
                    logger.log(Level.SEVERE, "--- DO NOT REPORT THIS TO PAPER - THIS IS NOT A BUG OR A CRASH ---");
                }
                logger.log(Level.SEVERE, "------------------------------");
                if (isLongTimeout) {
                    if (server.hasStopped()) {
                        break;
                    }
                    server.forceTicks = true;
                    if (this.restart) {
                        RestartCommand.addShutdownHook(SpigotConfig.restartScript);
                    }
                    server.abnormalExit = true;
                    server.safeShutdown(false, this.restart);
                    try {
                        Thread.sleep(1000L);
                    }
                    catch (final InterruptedException e) {
                        e.printStackTrace();
                    }
                    if (!server.hasStopped()) {
                        server.close();
                        break;
                    }
                    break;
                }
            }
            try {
                Thread.sleep(1000L);
            }
            catch (final InterruptedException ex) {
                this.interrupt();
            }
        }
    }
    
    private static void dumpThread(final ThreadInfo thread, final Logger logger) {
        logger.log(Level.SEVERE, "------------------------------");
        logger.log(Level.SEVERE, "Current Thread: " + thread.getThreadName());
        logger.log(Level.SEVERE, "\tPID: " + thread.getThreadId() + " | Suspended: " + thread.isSuspended() + " | Native: " + thread.isInNative() + " | State: " + String.valueOf(thread.getThreadState()));
        if (thread.getLockedMonitors().length != 0) {
            logger.log(Level.SEVERE, "\tThread is waiting on monitor(s):");
            final MonitorInfo[] lockedMonitors = thread.getLockedMonitors();
            for (int length = lockedMonitors.length, i = 0; i < length; ++i) {
                final MonitorInfo monitor = lockedMonitors[i];
                logger.log(Level.SEVERE, "\t\tLocked on:" + String.valueOf(monitor.getLockedStackFrame()));
            }
        }
        logger.log(Level.SEVERE, "\tStack:");
        final StackTraceElement[] deobfuscateStacktrace = StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(thread.getStackTrace());
        for (int length2 = deobfuscateStacktrace.length, j = 0; j < length2; ++j) {
            final StackTraceElement stack = deobfuscateStacktrace[j];
            logger.log(Level.SEVERE, "\t\t" + String.valueOf(stack));
        }
    }
    
    static {
        DISABLE_WATCHDOG = Boolean.getBoolean("disable.watchdog");
    }
}
