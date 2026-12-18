// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.chase;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.commands.ChaseCommand;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import java.util.NoSuchElementException;
import java.util.Locale;
import java.util.Scanner;
import java.io.StringReader;
import java.io.IOException;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.IOUtils;
import java.net.Socket;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

public class ChaseClient
{
    private static final Logger LOGGER;
    private static final int RECONNECT_INTERVAL_SECONDS = 5;
    private final String serverHost;
    private final int serverPort;
    private final MinecraftServer server;
    private volatile boolean wantsToRun;
    private Socket socket;
    private Thread thread;
    
    public ChaseClient(final String serverHost, final int serverPort, final MinecraftServer server) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        this.server = server;
    }
    
    public void start() {
        if (this.thread != null && this.thread.isAlive()) {
            ChaseClient.LOGGER.warn("Remote control client was asked to start, but it is already running. Will ignore.");
        }
        this.wantsToRun = true;
        (this.thread = new Thread(this::run, "chase-client")).setDaemon(true);
        this.thread.start();
    }
    
    public void stop() {
        this.wantsToRun = false;
        IOUtils.closeQuietly(this.socket);
        this.socket = null;
        this.thread = null;
    }
    
    public void run() {
        final String string = this.serverHost + ":" + this.serverPort;
        while (this.wantsToRun) {
            try {
                ChaseClient.LOGGER.info("Connecting to remote control server {}", string);
                this.socket = new Socket(this.serverHost, this.serverPort);
                ChaseClient.LOGGER.info("Connected to remote control server! Will continuously execute the command broadcasted by that server.");
                try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.US_ASCII))) {
                    while (this.wantsToRun) {
                        final String line = bufferedReader.readLine();
                        if (line == null) {
                            ChaseClient.LOGGER.warn("Lost connection to remote control server {}. Will retry in {}s.", string, 5);
                            break;
                        }
                        this.handleMessage(line);
                    }
                }
                catch (final IOException var8) {
                    ChaseClient.LOGGER.warn("Lost connection to remote control server {}. Will retry in {}s.", string, 5);
                }
            }
            catch (final IOException var9) {
                ChaseClient.LOGGER.warn("Failed to connect to remote control server {}. Will retry in {}s.", string, 5);
            }
            if (this.wantsToRun) {
                try {
                    Thread.sleep(5000L);
                }
                catch (final InterruptedException ex) {}
            }
        }
    }
    
    private void handleMessage(final String message) {
        try (final Scanner scanner = new Scanner(new StringReader(message))) {
            scanner.useLocale(Locale.ROOT);
            final String string = scanner.next();
            if ("t".equals(string)) {
                this.handleTeleport(scanner);
            }
            else {
                ChaseClient.LOGGER.warn("Unknown message type '{}'", string);
            }
        }
        catch (final NoSuchElementException var7) {
            ChaseClient.LOGGER.warn("Could not parse message '{}', ignoring", message);
        }
    }
    
    private void handleTeleport(final Scanner scanner) {
        this.parseTarget(scanner).ifPresent(teleportTarget -> this.executeCommand(String.format(Locale.ROOT, "execute in %s run tp @s %.3f %.3f %.3f %.3f %.3f", teleportTarget.level.identifier(), teleportTarget.pos.x, teleportTarget.pos.y, teleportTarget.pos.z, teleportTarget.rot.y, teleportTarget.rot.x)));
    }
    
    private Optional<TeleportTarget> parseTarget(final Scanner scanner) {
        final ResourceKey<Level> resourceKey = ChaseCommand.DIMENSION_NAMES.get(scanner.next());
        if (resourceKey == null) {
            return Optional.empty();
        }
        final float f = scanner.nextFloat();
        final float f2 = scanner.nextFloat();
        final float f3 = scanner.nextFloat();
        final float f4 = scanner.nextFloat();
        final float f5 = scanner.nextFloat();
        return Optional.of(new TeleportTarget(resourceKey, new Vec3(f, f2, f3), new Vec2(f5, f4)));
    }
    
    private void executeCommand(final String command) {
        this.server.execute(() -> {
            final List<ServerPlayer> players = this.server.getPlayerList().getPlayers();
            if (!players.isEmpty()) {
                final ServerPlayer serverPlayer = (ServerPlayer)players.get(0);
                final ServerLevel serverLevel = this.server.overworld();
                final CommandSourceStack commandSourceStack = new CommandSourceStack(serverPlayer.commandSource(), Vec3.atLowerCornerOf(serverLevel.getRespawnData().pos()), Vec2.ZERO, serverLevel, LevelBasedPermissionSet.OWNER, "", CommonComponents.EMPTY, this.server, serverPlayer);
                final Commands commands = this.server.getCommands();
                commands.performPrefixedCommand(commandSourceStack, command);
            }
        });
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record TeleportTarget(ResourceKey<Level> level, Vec3 pos, Vec2 rot) {}
}
