/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.rcon.thread;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.List;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.rcon.thread.GenericThread;
import net.minecraft.server.rcon.thread.RconClient;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class RconThread
extends GenericThread {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ServerSocket socket;
    private final String rconPassword;
    private final List<RconClient> clients = Lists.newArrayList();
    private final ServerInterface serverInterface;
    private static transient /* synthetic */ String ALyctYpOlQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RconThread(ServerInterface serverInterface, ServerSocket socket, String rconPassword) {
        super("RCON Listener");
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
            while (this.running) {
                try {
                    Socket socket = this.socket.accept();
                    RconClient rconClient = new RconClient(this.serverInterface, this.rconPassword, socket);
                    rconClient.start();
                    this.clients.add(rconClient);
                    this.clearClients();
                }
                catch (SocketTimeoutException var7) {
                    this.clearClients();
                }
                catch (IOException var8) {
                    if (!this.running) continue;
                    LOGGER.info("IO exception: ", var8);
                }
            }
        }
        finally {
            this.closeSocket(this.socket);
        }
    }

    public static @Nullable RconThread create(ServerInterface serverInterface) {
        int i;
        DedicatedServerProperties properties = serverInterface.getProperties();
        String serverIp = properties.rconIp;
        if (serverIp.isEmpty()) {
            serverIp = "0.0.0.0";
        }
        if (0 < (i = properties.rconPort) && 65535 >= i) {
            String string = properties.rconPassword;
            if (string.isEmpty()) {
                LOGGER.warn("No rcon password set in server.properties, rcon disabled!");
                return null;
            }
            try {
                ServerSocket serverSocket = new ServerSocket(i, 0, InetAddress.getByName(serverIp));
                serverSocket.setSoTimeout(500);
                RconThread rconThread = new RconThread(serverInterface, serverSocket, string);
                if (!rconThread.start()) {
                    return null;
                }
                LOGGER.info("RCON running on {}:{}", (Object)serverIp, (Object)i);
                return rconThread;
            }
            catch (IOException var7) {
                LOGGER.warn("Unable to initialise RCON on {}:{}", serverIp, i, var7);
                return null;
            }
        }
        LOGGER.warn("Invalid rcon port {} found in server.properties, rcon disabled!", (Object)i);
        return null;
    }

    @Override
    public void stop() {
        this.running = false;
        this.closeSocket(this.socket);
        super.stop();
        for (RconClient rconClient : this.clients) {
            if (!rconClient.isRunning()) continue;
            rconClient.stop();
        }
        this.clients.clear();
    }

    public void stopNonBlocking() {
        this.running = false;
        for (RconClient client : this.clients) {
            client.running = false;
        }
    }

    private void closeSocket(ServerSocket socket) {
        LOGGER.debug("closeSocket: {}", (Object)socket);
        try {
            socket.close();
        }
        catch (IOException var3) {
            LOGGER.warn("Failed to close socket", var3);
        }
    }
}

