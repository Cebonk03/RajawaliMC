// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.bytesocks.ws;

import me.lucko.spark.paper.lib.bytesocks.ws.framing.PongFrame;
import me.lucko.spark.paper.lib.bytesocks.ws.framing.Framedata;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ServerHandshake;
import me.lucko.spark.paper.lib.bytesocks.ws.exceptions.InvalidDataException;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.HandshakeImpl1Server;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ServerHandshakeBuilder;
import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ClientHandshake;
import me.lucko.spark.paper.lib.bytesocks.ws.drafts.Draft;
import me.lucko.spark.paper.lib.bytesocks.ws.framing.PingFrame;

public abstract class WebSocketAdapter implements WebSocketListener
{
    private PingFrame pingFrame;
    
    @Override
    public ServerHandshakeBuilder onWebsocketHandshakeReceivedAsServer(final WebSocket conn, final Draft draft, final ClientHandshake request) throws InvalidDataException {
        return (ServerHandshakeBuilder)new HandshakeImpl1Server();
    }
    
    @Override
    public void onWebsocketHandshakeReceivedAsClient(final WebSocket conn, final ClientHandshake request, final ServerHandshake response) throws InvalidDataException {
    }
    
    @Override
    public void onWebsocketHandshakeSentAsClient(final WebSocket conn, final ClientHandshake request) throws InvalidDataException {
    }
    
    @Override
    public void onWebsocketPing(final WebSocket conn, final Framedata f) {
        conn.sendFrame((Framedata)new PongFrame((PingFrame)f));
    }
    
    @Override
    public void onWebsocketPong(final WebSocket conn, final Framedata f) {
    }
    
    @Override
    public PingFrame onPreparePing(final WebSocket conn) {
        if (this.pingFrame == null) {
            this.pingFrame = new PingFrame();
        }
        return this.pingFrame;
    }
}
