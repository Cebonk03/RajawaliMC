// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.bytesocks.ws;

import java.net.InetSocketAddress;
import me.lucko.spark.paper.lib.bytesocks.ws.framing.PingFrame;
import me.lucko.spark.paper.lib.bytesocks.ws.framing.Framedata;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.Handshakedata;
import java.nio.ByteBuffer;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ServerHandshake;
import me.lucko.spark.paper.lib.bytesocks.ws.exceptions.InvalidDataException;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ServerHandshakeBuilder;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ClientHandshake;
import me.lucko.spark.paper.lib.bytesocks.ws.drafts.Draft;

public interface WebSocketListener
{
    ServerHandshakeBuilder onWebsocketHandshakeReceivedAsServer(final WebSocket p0, final Draft p1, final ClientHandshake p2) throws InvalidDataException;
    
    void onWebsocketHandshakeReceivedAsClient(final WebSocket p0, final ClientHandshake p1, final ServerHandshake p2) throws InvalidDataException;
    
    void onWebsocketHandshakeSentAsClient(final WebSocket p0, final ClientHandshake p1) throws InvalidDataException;
    
    void onWebsocketMessage(final WebSocket p0, final String p1);
    
    void onWebsocketMessage(final WebSocket p0, final ByteBuffer p1);
    
    void onWebsocketOpen(final WebSocket p0, final Handshakedata p1);
    
    void onWebsocketClose(final WebSocket p0, final int p1, final String p2, final boolean p3);
    
    void onWebsocketClosing(final WebSocket p0, final int p1, final String p2, final boolean p3);
    
    void onWebsocketCloseInitiated(final WebSocket p0, final int p1, final String p2);
    
    void onWebsocketError(final WebSocket p0, final Exception p1);
    
    void onWebsocketPing(final WebSocket p0, final Framedata p1);
    
    PingFrame onPreparePing(final WebSocket p0);
    
    void onWebsocketPong(final WebSocket p0, final Framedata p1);
    
    void onWriteDemand(final WebSocket p0);
    
    InetSocketAddress getLocalSocketAddress(final WebSocket p0);
    
    InetSocketAddress getRemoteSocketAddress(final WebSocket p0);
}
