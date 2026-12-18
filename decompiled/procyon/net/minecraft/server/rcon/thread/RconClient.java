// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon.thread;

import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import net.minecraft.server.rcon.PktUtils;
import java.io.BufferedInputStream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.rcon.RconConsoleSource;
import net.minecraft.server.dedicated.DedicatedServer;
import java.net.Socket;
import org.slf4j.Logger;

public class RconClient extends GenericThread
{
    private static final Logger LOGGER;
    private static final int SERVERDATA_AUTH = 3;
    private static final int SERVERDATA_EXECCOMMAND = 2;
    private static final int SERVERDATA_RESPONSE_VALUE = 0;
    private static final int SERVERDATA_AUTH_RESPONSE = 2;
    private static final int SERVERDATA_AUTH_FAILURE = -1;
    private boolean authed;
    private final Socket client;
    private final byte[] buf;
    private final String rconPassword;
    private final DedicatedServer serverInterface;
    private final RconConsoleSource rconConsoleSource;
    
    RconClient(final ServerInterface serverInterface, final String rconPassword, final Socket client) {
        super("RCON Client " + String.valueOf(client.getInetAddress()));
        this.buf = new byte[1460];
        this.serverInterface = (DedicatedServer)serverInterface;
        this.client = client;
        try {
            this.client.setSoTimeout(0);
        }
        catch (final Exception var5) {
            super.running = false;
        }
        this.rconPassword = rconPassword;
        this.rconConsoleSource = new RconConsoleSource(this.serverInterface, client.getRemoteSocketAddress());
    }
    
    @Override
    public void run() {
        try {
            while (super.running) {
                final BufferedInputStream bufferedInputStream = new BufferedInputStream(this.client.getInputStream());
                final int i = bufferedInputStream.read(this.buf, 0, 1460);
                if (10 > i) {
                    return;
                }
                int i2 = 0;
                final int i3 = PktUtils.intFromByteArray(this.buf, 0, i);
                if (i3 != i - 4) {
                    return;
                }
                i2 += 4;
                final int i4 = PktUtils.intFromByteArray(this.buf, i2, i);
                i2 += 4;
                final int i5 = PktUtils.intFromByteArray(this.buf, i2);
                i2 += 4;
                switch (i5) {
                    case 2: {
                        if (this.authed) {
                            final String string1 = PktUtils.stringFromByteArray(this.buf, i2, i);
                            try {
                                this.sendCmdResponse(i4, this.serverInterface.runCommand(this.rconConsoleSource, string1));
                            }
                            catch (final Exception var15) {
                                this.sendCmdResponse(i4, "Error executing: " + string1 + " (" + var15.getMessage());
                            }
                            continue;
                        }
                        this.sendAuthFailure();
                        continue;
                    }
                    case 3: {
                        final String string2 = PktUtils.stringFromByteArray(this.buf, i2, i);
                        i2 += string2.length();
                        if (!string2.isEmpty() && string2.equals(this.rconPassword)) {
                            this.authed = true;
                            this.send(i4, 2, "");
                            continue;
                        }
                        this.authed = false;
                        this.sendAuthFailure();
                        continue;
                    }
                    default: {
                        this.sendCmdResponse(i4, String.format(Locale.ROOT, "Unknown request %s", Integer.toHexString(i5)));
                        continue;
                    }
                }
            }
        }
        catch (final IOException ex) {}
        catch (final Exception var16) {
            RconClient.LOGGER.error("Exception whilst parsing RCON input", var16);
        }
        finally {
            this.closeSocket();
            RconClient.LOGGER.info("Thread {} shutting down", super.name);
            super.running = false;
        }
    }
    
    private void send(final int id, final int type, final String message) throws IOException {
        final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(1248);
        final DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        final byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        dataOutputStream.writeInt(Integer.reverseBytes(bytes.length + 10));
        dataOutputStream.writeInt(Integer.reverseBytes(id));
        dataOutputStream.writeInt(Integer.reverseBytes(type));
        dataOutputStream.write(bytes);
        dataOutputStream.write(0);
        dataOutputStream.write(0);
        this.client.getOutputStream().write(byteArrayOutputStream.toByteArray());
    }
    
    private void sendAuthFailure() throws IOException {
        this.send(-1, 2, "");
    }
    
    private void sendCmdResponse(final int id, String message) throws IOException {
        int len = message.length();
        do {
            final int i = (4096 <= len) ? 4096 : len;
            this.send(id, 0, message.substring(0, i));
            message = message.substring(i);
            len = message.length();
        } while (0 != len);
    }
    
    @Override
    public void stop() {
        super.running = false;
        this.closeSocket();
        super.stop();
    }
    
    private void closeSocket() {
        try {
            this.client.close();
        }
        catch (final IOException var2) {
            RconClient.LOGGER.warn("Failed to close socket", var2);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
