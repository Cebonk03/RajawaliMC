// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.apache.logging.log4j.LogManager;
import net.minecraft.server.MinecraftServer;

public class ServerShutdownThread extends Thread
{
    private final MinecraftServer server;
    
    public ServerShutdownThread(final MinecraftServer server) {
        this.server = server;
    }
    
    @Override
    public void run() {
        try {
            this.server.safeShutdown(false, false);
            for (int i = 1000; i > 0 && !this.server.hasStopped(); i -= 100) {
                Thread.sleep(100L);
            }
            if (this.server.hasStopped()) {
                while (!this.server.hasFullyShutdown) {
                    Thread.sleep(1000L);
                }
                return;
            }
            this.server.forceTicks = true;
            this.server.close();
            while (!this.server.hasFullyShutdown) {
                Thread.sleep(1000L);
            }
        }
        catch (final InterruptedException e) {
            e.printStackTrace();
        }
        finally {
            LogManager.shutdown();
        }
    }
}
