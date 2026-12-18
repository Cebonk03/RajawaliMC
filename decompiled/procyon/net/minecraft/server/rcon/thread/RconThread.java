// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon.thread;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import java.net.InetAddress;
import java.net.Socket;
import java.io.IOException;
import java.net.SocketTimeoutException;
import com.google.common.collect.Lists;
import net.minecraft.server.ServerInterface;
import java.util.List;
import java.net.ServerSocket;
import org.slf4j.Logger;

public class RconThread extends GenericThread
{
    private static final Logger LOGGER;
    private final ServerSocket socket;
    private final String rconPassword;
    private final List<RconClient> clients;
    private final ServerInterface serverInterface;
    
    private RconThread(final ServerInterface serverInterface, final ServerSocket socket, final String rconPassword) {
        super("RCON Listener");
        this.clients = (List<RconClient>)Lists.newArrayList();
        this.serverInterface = serverInterface;
        this.socket = socket;
        this.rconPassword = rconPassword;
    }
    
    private void clearClients() {
        this.clients.removeIf(rconClient -> !rconClient.isRunning());
    }
    
    @Override
    public void run() {
        try {
            while (super.running) {
                try {
                    final Socket socket = this.socket.accept();
                    final RconClient rconClient = new RconClient(this.serverInterface, this.rconPassword, socket);
                    rconClient.start();
                    this.clients.add(rconClient);
                    this.clearClients();
                }
                catch (final SocketTimeoutException var7) {
                    this.clearClients();
                }
                catch (final IOException var8) {
                    if (!super.running) {
                        continue;
                    }
                    RconThread.LOGGER.info("IO exception: ", var8);
                }
            }
        }
        finally {
            this.closeSocket(this.socket);
        }
    }
    
    public static RconThread create(final ServerInterface serverInterface) {
        final DedicatedServerProperties properties = serverInterface.getProperties();
        String serverIp = properties.rconIp;
        if (serverIp.isEmpty()) {
            serverIp = "0.0.0.0";
        }
        final int i = properties.rconPort;
        if (0 < i && 65535 >= i) {
            final String string = properties.rconPassword;
            if (string.isEmpty()) {
                RconThread.LOGGER.warn("No rcon password set in server.properties, rcon disabled!");
                return null;
            }
            try {
                final ServerSocket serverSocket = new ServerSocket(i, 0, InetAddress.getByName(serverIp));
                serverSocket.setSoTimeout(500);
                final RconThread rconThread = new RconThread(serverInterface, serverSocket, string);
                if (!rconThread.start()) {
                    return null;
                }
                RconThread.LOGGER.info("RCON running on {}:{}", serverIp, i);
                return rconThread;
            }
            catch (final IOException var7) {
                RconThread.LOGGER.warn("Unable to initialise RCON on {}:{}", serverIp, i, var7);
                return null;
            }
        }
        RconThread.LOGGER.warn("Invalid rcon port {} found in server.properties, rcon disabled!", (Object)i);
        return null;
    }
    
    @Override
    public void stop() {
        super.running = false;
        this.closeSocket(this.socket);
        super.stop();
        for (final RconClient rconClient : this.clients) {
            if (rconClient.isRunning()) {
                rconClient.stop();
            }
        }
        this.clients.clear();
    }
    
    public void stopNonBlocking() {
        super.running = false;
        for (final RconClient client : this.clients) {
            client.running = false;
        }
    }
    
    private void closeSocket(final ServerSocket socket) {
        RconThread.LOGGER.debug("closeSocket: {}", socket);
        try {
            socket.close();
        }
        catch (final IOException var3) {
            RconThread.LOGGER.warn("Failed to close socket", var3);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
