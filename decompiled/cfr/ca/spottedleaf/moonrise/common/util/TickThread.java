/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.util;

import ca.spottedleaf.moonrise.common.util.EntityUtil;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import com.universeprojects.util.thread.Threads;
import com.universeprojects.util.thread.world.WorldThread;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TickThread
extends Thread {
    private static final Logger LOGGER = LoggerFactory.getLogger(TickThread.class);
    public static final boolean HARD_THROW = !Boolean.getBoolean("universespigot.disableHardThrow");
    public final int id;
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger();
    private static transient /* synthetic */ String jqgTnDIdvU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static String getThreadContext() {
        Thread thread = Thread.currentThread();
        return "thread=" + thread.getName() + " tickThread=" + (thread instanceof TickThread) + " worldThread=" + (thread instanceof WorldThread) + " iteratingOverLevels=" + MinecraftServer.getServer().isIteratingOverLevels;
    }

    @Deprecated
    public static void ensureTickThread(String reason) {
        if (!TickThread.isTickThread()) {
            LOGGER.error("Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext(), new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }

    public static void ensureTickThread(Level world, BlockPos pos, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, pos)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(pos);
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Level world, BlockPos pos, int blockRadius, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, pos, blockRadius)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(pos) + ", block_radius=" + blockRadius;
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Level world, ChunkPos pos, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, pos)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", chunk_pos=" + String.valueOf(pos);
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Level world, int chunkX, int chunkZ, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, chunkX, chunkZ)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", chunk_pos=" + String.valueOf(new ChunkPos(chunkX, chunkZ));
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Entity entity, String reason) {
        if (!TickThread.isTickThreadFor(entity)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", entity=" + EntityUtil.dumpEntity(entity);
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Level world, AABB aabb, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, aabb)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", aabb=" + String.valueOf(aabb);
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(Level world, double blockX, double blockZ, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world, blockX, blockZ)) {
            String ex = "Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(new Vec3(blockX, 0.0, blockZ));
            LOGGER.error(ex, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public static void ensureTickThread(ServerLevel world, String reason) {
        if (!world.inUnloadState && !TickThread.isTickThreadFor(world)) {
            LOGGER.error("Thread failed main thread check: " + reason + ", context=" + TickThread.getThreadContext() + ", world=" + world.getWorld().getName(), new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }

    public static void ensureOnlyTickThread(String reason) {
        if (!TickThread.isTickThread() || TickThread.isWorldThread()) {
            LOGGER.error("Thread " + Thread.currentThread().getName() + " failed main thread ONLY tick thread check: " + reason, new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }

    public static void ensureTickThreadOrAsyncThread(ServerLevel world, String reason) {
        boolean isValid;
        boolean bl = isValid = !TickThread.isTickThread() || TickThread.isTickThreadFor(world);
        if (!world.inUnloadState && !isValid) {
            LOGGER.error("Thread failed main thread or async thread check: " + reason + ", context=" + TickThread.getThreadContext() + " world=" + world.getWorld().getName(), new Throwable());
            if (HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }

    public static boolean isTickThreadForInternal(Level world) {
        Thread currentThread = Thread.currentThread();
        if (currentThread instanceof WorldThread) {
            WorldThread serverLevelTickThread = (WorldThread)currentThread;
            return serverLevelTickThread.tickingLevel == world;
        }
        return currentThread instanceof TickThread;
    }

    public static boolean isTickThreadFor(Level world) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isWorldThread() {
        return Thread.currentThread() instanceof WorldThread;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean isWorldThreadFor(Entity entity) {
        Thread thread = Thread.currentThread();
        if (!(thread instanceof WorldThread)) return false;
        WorldThread worldThread = (WorldThread)thread;
        if (worldThread.tickingLevel != entity.level()) return false;
        return true;
    }

    public TickThread(String name) {
        this((Runnable)null, name);
    }

    public TickThread(Runnable run, String name) {
        this(null, run, name);
    }

    public TickThread(ThreadGroup group, Runnable run, String name) {
        this(group, run, name, ID_GENERATOR.incrementAndGet());
    }

    private TickThread(ThreadGroup group, Runnable run, String name, int id) {
        super(group, run, name);
        this.id = id;
    }

    public static TickThread getCurrentTickThread() {
        return (TickThread)Thread.currentThread();
    }

    public static boolean isTickThread() {
        return Thread.currentThread() instanceof TickThread || Threads.IS_TRACKER_THREAD.get() != false;
    }

    public static boolean isShutdownThread() {
        return false;
    }

    public static boolean isTickThreadFor(Level world, BlockPos pos) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, BlockPos pos, int blockRadius) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, ChunkPos pos) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, Vec3 pos) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, int chunkX, int chunkZ) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, AABB aabb) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, double blockX, double blockZ) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, Vec3 position, Vec3 deltaMovement, int buffer) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, int fromChunkX, int fromChunkZ, int toChunkX, int toChunkZ) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Level world, int chunkX, int chunkZ, int radius) {
        return TickThread.isTickThreadForInternal(world);
    }

    public static boolean isTickThreadFor(Entity entity) {
        return entity == null ? true : TickThread.isTickThreadForInternal(entity.level());
    }
}

