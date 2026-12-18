/*
 * Decompiled with CFR 0.152.
 */
package org.spigotmc;

import com.google.common.collect.ImmutableList;
import java.io.File;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.event.player.PlayerKickEvent;
import org.spigotmc.SpigotConfig;
import org.spigotmc.WatchdogThread;

public class RestartCommand
extends Command {
    private static transient /* synthetic */ String iiThjErkhr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RestartCommand(String name) {
        super(name);
        this.description = "Restarts the server";
        this.usageMessage = "/restart";
        this.setPermission("bukkit.command.restart");
    }

    @Override
    public boolean execute(CommandSender sender, String currentAlias, String[] args) {
        if (this.testPermission(sender)) {
            MinecraftServer.getServer().processQueue.add(RestartCommand::restart);
        }
        return true;
    }

    public static void restart() {
        RestartCommand.restart(SpigotConfig.restartScript);
    }

    private static void restart(String restartScript) {
        try {
            boolean isRestarting = RestartCommand.addShutdownHook(restartScript);
            if (isRestarting) {
                System.out.println("Attempting to restart with " + SpigotConfig.restartScript);
            } else {
                System.out.println("Startup script '" + SpigotConfig.restartScript + "' does not exist! Stopping server.");
            }
            WatchdogThread.doStop();
            RestartCommand.shutdownServer(isRestarting);
        }
        catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void shutdownServer(boolean isRestarting) {
        if (MinecraftServer.getServer().isSameThread()) {
            for (ServerPlayer p : ImmutableList.copyOf(MinecraftServer.getServer().getPlayerList().players)) {
                p.connection.disconnect(CraftChatMessage.fromStringOrEmpty(SpigotConfig.restartMessage, true), PlayerKickEvent.Cause.RESTART_COMMAND);
            }
            try {
                Thread.sleep(100L);
            }
            catch (InterruptedException interruptedException) {
                // empty catch block
            }
            RestartCommand.closeSocket();
            try {
                MinecraftServer.getServer().close();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            System.exit(0);
        } else {
            MinecraftServer.getServer().safeShutdown(false, isRestarting);
            try {
                Thread.sleep(10000L);
            }
            catch (InterruptedException interruptedException) {
                // empty catch block
            }
            if (MinecraftServer.getServer().isStopped()) {
                return;
            }
            RestartCommand.closeSocket();
            System.exit(0);
        }
    }

    private static void closeSocket() {
        MinecraftServer.getServer().getConnection().stop();
        try {
            Thread.sleep(100L);
        }
        catch (InterruptedException interruptedException) {
            // empty catch block
        }
    }

    public static boolean addShutdownHook(String restartScript) {
        String[] split = restartScript.split(" ");
        if (split.length > 0 && new File(split[0]).isFile()) {
            Thread shutdownHook = new Thread(() -> {
                try {
                    String os = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
                    if (os.contains("win")) {
                        Runtime.getRuntime().exec("cmd /c start " + restartScript);
                    } else {
                        Runtime.getRuntime().exec("sh " + restartScript);
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            });
            shutdownHook.setDaemon(true);
            Runtime.getRuntime().addShutdownHook(shutdownHook);
            return true;
        }
        return false;
    }
}

