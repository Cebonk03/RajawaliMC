// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import java.util.Locale;
import java.io.File;
import com.google.common.collect.UnmodifiableIterator;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import com.google.common.collect.ImmutableList;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;

public class RestartCommand extends Command
{
    public RestartCommand(final String name) {
        super(name);
        this.description = "Restarts the server";
        this.usageMessage = "/restart";
        this.setPermission("bukkit.command.restart");
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String currentAlias, final String[] args) {
        if (this.testPermission(sender)) {
            MinecraftServer.getServer().processQueue.add(RestartCommand::restart);
        }
        return true;
    }
    
    public static void restart() {
        restart(SpigotConfig.restartScript);
    }
    
    private static void restart(final String restartScript) {
        try {
            final boolean isRestarting = addShutdownHook(restartScript);
            if (isRestarting) {
                System.out.println("Attempting to restart with " + SpigotConfig.restartScript);
            }
            else {
                System.out.println("Startup script '" + SpigotConfig.restartScript + "' does not exist! Stopping server.");
            }
            WatchdogThread.doStop();
            shutdownServer(isRestarting);
        }
        catch (final Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private static void shutdownServer(final boolean isRestarting) {
        if (MinecraftServer.getServer().isSameThread()) {
            for (final ServerPlayer p : ImmutableList.copyOf((Collection<?>)MinecraftServer.getServer().getPlayerList().players)) {
                p.connection.disconnect(CraftChatMessage.fromStringOrEmpty(SpigotConfig.restartMessage, true), PlayerKickEvent.Cause.RESTART_COMMAND);
            }
            try {
                Thread.sleep(100L);
            }
            catch (final InterruptedException ex) {}
            closeSocket();
            try {
                MinecraftServer.getServer().close();
            }
            catch (final Throwable t) {}
            System.exit(0);
        }
        else {
            MinecraftServer.getServer().safeShutdown(false, isRestarting);
            try {
                Thread.sleep(10000L);
            }
            catch (final InterruptedException ex2) {}
            if (MinecraftServer.getServer().isStopped()) {
                return;
            }
            closeSocket();
            System.exit(0);
        }
    }
    
    private static void closeSocket() {
        MinecraftServer.getServer().getConnection().stop();
        try {
            Thread.sleep(100L);
        }
        catch (final InterruptedException ex) {}
    }
    
    public static boolean addShutdownHook(final String restartScript) {
        final String[] split = restartScript.split(" ");
        if (split.length > 0 && new File(split[0]).isFile()) {
            final Thread shutdownHook = new Thread(() -> {
                try {
                    final String os = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
                    if (os.contains("win")) {
                        Runtime.getRuntime().exec("cmd /c start " + restartScript);
                    }
                    else {
                        Runtime.getRuntime().exec("sh " + restartScript);
                    }
                }
                catch (final Exception e) {
                    e.printStackTrace();
                }
                return;
            });
            shutdownHook.setDaemon(true);
            Runtime.getRuntime().addShutdownHook(shutdownHook);
            return true;
        }
        return false;
    }
}
