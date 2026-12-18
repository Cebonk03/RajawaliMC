// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.chase;

import java.util.Locale;
import com.mojang.logging.LogUtils;
import net.minecraft.server.commands.ChaseCommand;
import net.minecraft.server.level.ServerPlayer;
import java.nio.channels.ClosedByInterruptException;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.Collection;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import org.apache.commons.io.IOUtils;
import net.minecraft.util.Util;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;
import java.net.ServerSocket;
import net.minecraft.server.players.PlayerList;
import org.slf4j.Logger;

public class ChaseServer
{
    private static final Logger LOGGER;
    private final String serverBindAddress;
    private final int serverPort;
    private final PlayerList playerList;
    private final int broadcastIntervalMs;
    private volatile boolean wantsToRun;
    private ServerSocket serverSocket;
    private final CopyOnWriteArrayList<Socket> clientSockets;
    
    public ChaseServer(final String serverBindAddress, final int serverPort, final PlayerList playerList, final int broadcastIntervalMs) {
        this.clientSockets = new CopyOnWriteArrayList<Socket>();
        this.serverBindAddress = serverBindAddress;
        this.serverPort = serverPort;
        this.playerList = playerList;
        this.broadcastIntervalMs = broadcastIntervalMs;
    }
    
    public void start() throws IOException {
        if (this.serverSocket != null && !this.serverSocket.isClosed()) {
            ChaseServer.LOGGER.warn("Remote control server was asked to start, but it is already running. Will ignore.");
        }
        else {
            this.wantsToRun = true;
            this.serverSocket = new ServerSocket(this.serverPort, 50, InetAddress.getByName(this.serverBindAddress));
            final Thread thread = new Thread(this::runAcceptor, "chase-server-acceptor");
            thread.setDaemon(true);
            thread.start();
            final Thread thread2 = new Thread(this::runSender, "chase-server-sender");
            thread2.setDaemon(true);
            thread2.start();
        }
    }
    
    private void runSender() {
        PlayerPosition playerPosition = null;
        while (this.wantsToRun) {
            if (!this.clientSockets.isEmpty()) {
                final PlayerPosition playerPosition2 = this.getPlayerPosition();
                if (playerPosition2 != null && !playerPosition2.equals(playerPosition)) {
                    playerPosition = playerPosition2;
                    final byte[] bytes = playerPosition2.format().getBytes(StandardCharsets.US_ASCII);
                    for (final Socket socket : this.clientSockets) {
                        if (!socket.isClosed()) {
                            Util.ioPool().execute(() -> {
                                try {
                                    final OutputStream outputStream = socket.getOutputStream();
                                    outputStream.write(bytes);
                                    outputStream.flush();
                                }
                                catch (final IOException var3x) {
                                    ChaseServer.LOGGER.info("Remote control client socket got an IO exception and will be closed", var3x);
                                    IOUtils.closeQuietly(socket);
                                }
                                return;
                            });
                        }
                    }
                }
                final List<Socket> list = this.clientSockets.stream().filter(Socket::isClosed).collect((Collector<? super Object, ?, List<Socket>>)Collectors.toList());
                this.clientSockets.removeAll(list);
            }
            if (this.wantsToRun) {
                try {
                    Thread.sleep(this.broadcastIntervalMs);
                }
                catch (final InterruptedException ex) {}
            }
        }
    }
    
    public void stop() {
        this.wantsToRun = false;
        IOUtils.closeQuietly(this.serverSocket);
        this.serverSocket = null;
    }
    
    private void runAcceptor() {
        try {
            while (this.wantsToRun) {
                if (this.serverSocket != null) {
                    ChaseServer.LOGGER.info("Remote control server is listening for connections on port {}", (Object)this.serverPort);
                    final Socket socket = this.serverSocket.accept();
                    ChaseServer.LOGGER.info("Remote control server received client connection on port {}", (Object)socket.getPort());
                    this.clientSockets.add(socket);
                }
            }
        }
        catch (final ClosedByInterruptException var6) {
            if (this.wantsToRun) {
                ChaseServer.LOGGER.info("Remote control server closed by interrupt");
            }
        }
        catch (final IOException var7) {
            if (this.wantsToRun) {
                ChaseServer.LOGGER.error("Remote control server closed because of an IO exception", var7);
            }
        }
        finally {
            IOUtils.closeQuietly(this.serverSocket);
        }
        ChaseServer.LOGGER.info("Remote control server is now stopped");
        this.wantsToRun = false;
    }
    
    private PlayerPosition getPlayerPosition() {
        final List<ServerPlayer> players = this.playerList.getPlayers();
        if (players.isEmpty()) {
            return null;
        }
        final ServerPlayer serverPlayer = players.get(0);
        final String string = ChaseCommand.DIMENSION_NAMES.inverse().get(serverPlayer.level().dimension());
        return (string == null) ? null : new PlayerPosition(string, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record PlayerPosition(String dimensionName, double x, double y, double z, float yRot, float xRot) {
        String format() {
            return String.format(Locale.ROOT, "t %s %.2f %.2f %.2f %.2f %.2f\n", this.dimensionName, this.x, this.y, this.z, this.yRot, this.xRot);
        }
    }
}
