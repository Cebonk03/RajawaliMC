// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.config.UniverseConfig;

public class AsyncCatcher
{
    public static void catchOp(final String reason) {
        if (!UniverseConfig.allowAsynchronousEventCalls && !TickThread.isTickThread()) {
            MinecraftServer.LOGGER.error("Thread {} failed main thread check: {}", Thread.currentThread().getName(), reason, new Throwable());
            throw new IllegalStateException("Asynchronous " + reason);
        }
    }
}
