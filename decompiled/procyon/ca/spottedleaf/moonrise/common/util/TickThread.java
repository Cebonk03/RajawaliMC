// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import org.slf4j.LoggerFactory;
import com.universeprojects.util.thread.Threads;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import com.universeprojects.util.thread.world.WorldThread;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;

public class TickThread extends Thread
{
    private static final Logger LOGGER;
    public static final boolean HARD_THROW;
    public final int id;
    private static final AtomicInteger ID_GENERATOR;
    
    private static String getThreadContext() {
        final Thread thread = Thread.currentThread();
        return "thread=" + thread.getName() + " tickThread=" + (thread instanceof TickThread) + " worldThread=" + (thread instanceof WorldThread) + " iteratingOverLevels=" + MinecraftServer.getServer().isIteratingOverLevels;
    }
    
    @Deprecated
    public static void ensureTickThread(final String reason) {
        if (!isTickThread()) {
            TickThread.LOGGER.error("Thread failed main thread check: " + reason + ", context=" + getThreadContext(), new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final BlockPos pos, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, pos)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(pos);
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final BlockPos pos, final int blockRadius, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, pos, blockRadius)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(pos) + ", block_radius=" + blockRadius;
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final ChunkPos pos, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, pos)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", chunk_pos=" + String.valueOf(pos);
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final int chunkX, final int chunkZ, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, chunkX, chunkZ)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", chunk_pos=" + String.valueOf(new ChunkPos(chunkX, chunkZ));
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Entity entity, final String reason) {
        if (!isTickThreadFor(entity)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", entity=" + EntityUtil.dumpEntity(entity);
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final AABB aabb, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, aabb)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", aabb=" + String.valueOf(aabb);
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final Level world, final double blockX, final double blockZ, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world, blockX, blockZ)) {
            final String ex = "Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + WorldUtil.getWorldName(world) + ", block_pos=" + String.valueOf(new Vec3(blockX, 0.0, blockZ));
            TickThread.LOGGER.error(ex, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(ex);
            }
        }
    }
    
    public static void ensureTickThread(final ServerLevel world, final String reason) {
        if (!world.inUnloadState && !isTickThreadFor(world)) {
            TickThread.LOGGER.error("Thread failed main thread check: " + reason + ", context=" + getThreadContext() + ", world=" + world.getWorld().getName(), new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }
    
    public static void ensureOnlyTickThread(final String reason) {
        if (!isTickThread() || isWorldThread()) {
            TickThread.LOGGER.error("Thread " + Thread.currentThread().getName() + " failed main thread ONLY tick thread check: " + reason, new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }
    
    public static void ensureTickThreadOrAsyncThread(final ServerLevel world, final String reason) {
        final boolean isValid = !isTickThread() || isTickThreadFor(world);
        if (!world.inUnloadState && !isValid) {
            TickThread.LOGGER.error("Thread failed main thread or async thread check: " + reason + ", context=" + getThreadContext() + " world=" + world.getWorld().getName(), new Throwable());
            if (TickThread.HARD_THROW) {
                throw new IllegalStateException(reason);
            }
        }
    }
    
    public static boolean isTickThreadForInternal(final Level world) {
        final Thread currentThread = Thread.currentThread();
        if (currentThread instanceof final WorldThread serverLevelTickThread) {
            return serverLevelTickThread.tickingLevel == world;
        }
        return currentThread instanceof TickThread;
    }
    
    public static boolean isTickThreadFor(final Level world) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isWorldThread() {
        return Thread.currentThread() instanceof WorldThread;
    }
    
    public static boolean isWorldThreadFor(final Entity entity) {
        final Thread currentThread = Thread.currentThread();
        if (currentThread instanceof final WorldThread worldThread) {
            if (worldThread.tickingLevel == entity.level()) {
                return true;
            }
        }
        return false;
    }
    
    public TickThread(final String name) {
        this((Runnable)null, name);
    }
    
    public TickThread(final Runnable run, final String name) {
        this(null, run, name);
    }
    
    public TickThread(final ThreadGroup group, final Runnable run, final String name) {
        this(group, run, name, TickThread.ID_GENERATOR.incrementAndGet());
    }
    
    private TickThread(final ThreadGroup group, final Runnable run, final String name, final int id) {
        super(group, run, name);
        this.id = id;
    }
    
    public static TickThread getCurrentTickThread() {
        return (TickThread)Thread.currentThread();
    }
    
    public static boolean isTickThread() {
        return Thread.currentThread() instanceof TickThread || Threads.IS_TRACKER_THREAD.get();
    }
    
    public static boolean isShutdownThread() {
        return false;
    }
    
    public static boolean isTickThreadFor(final Level world, final BlockPos pos) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final BlockPos pos, final int blockRadius) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final ChunkPos pos) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final Vec3 pos) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final int chunkX, final int chunkZ) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final AABB aabb) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final double blockX, final double blockZ) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final Vec3 position, final Vec3 deltaMovement, final int buffer) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final int fromChunkX, final int fromChunkZ, final int toChunkX, final int toChunkZ) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Level world, final int chunkX, final int chunkZ, final int radius) {
        return isTickThreadForInternal(world);
    }
    
    public static boolean isTickThreadFor(final Entity entity) {
        return entity == null || isTickThreadForInternal(entity.level());
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(TickThread.class);
        HARD_THROW = !Boolean.getBoolean("universespigot.disableHardThrow");
        ID_GENERATOR = new AtomicInteger();
    }
}
