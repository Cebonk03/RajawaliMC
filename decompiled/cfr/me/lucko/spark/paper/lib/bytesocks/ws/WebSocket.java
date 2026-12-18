/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.bytesocks.ws;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.util.Collection;
import javax.net.ssl.SSLSession;
import me.lucko.spark.paper.lib.bytesocks.ws.drafts.Draft;
import me.lucko.spark.paper.lib.bytesocks.ws.enums.Opcode;
import me.lucko.spark.paper.lib.bytesocks.ws.enums.ReadyState;
import me.lucko.spark.paper.lib.bytesocks.ws.framing.Framedata;
import me.lucko.spark.paper.lib.bytesocks.ws.protocols.IProtocol;

public interface WebSocket {
    public void close(int var1, String var2);

    public void close(int var1);

    public void close();

    public void closeConnection(int var1, String var2);

    public void send(String var1);

    public void send(ByteBuffer var1);

    public void send(byte[] var1);

    public void sendFrame(Framedata var1);

    public void sendFrame(Collection<Framedata> var1);

    public void sendPing();

    public void sendFragmentedFrame(Opcode var1, ByteBuffer var2, boolean var3);

    public boolean hasBufferedData();

    public InetSocketAddress getRemoteSocketAddress();

    public InetSocketAddress getLocalSocketAddress();

    public boolean isOpen();

    public boolean isClosing();

    public boolean isFlushAndClose();

    public boolean isClosed();

    public Draft getDraft();

    public ReadyState getReadyState();

    public String getResourceDescriptor();

    public <T> void setAttachment(T var1);

    public <T> T getAttachment();

    public boolean hasSSLSupport();

    public SSLSession getSSLSession() throws IllegalArgumentException;

    public IProtocol getProtocol();
}

