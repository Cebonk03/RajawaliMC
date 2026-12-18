// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.ws;

import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.proto.SparkProtos;
import java.security.PublicKey;
import me.lucko.spark.paper.proto.SparkWebSocketProtos;
import me.lucko.spark.paper.lib.protobuf.AbstractMessageLite;
import me.lucko.spark.paper.common.sampler.AbstractSampler;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.logging.Level;
import me.lucko.spark.paper.lib.bytesocks.BytesocksClient;
import me.lucko.spark.paper.common.sampler.Sampler;
import me.lucko.spark.paper.common.SparkPlatform;

public class ViewerSocket implements ViewerSocketConnection.Listener, AutoCloseable
{
    private static final long SOCKET_INITIAL_TIMEOUT;
    private static final long SOCKET_ESTABLISHED_TIMEOUT;
    private final SparkPlatform platform;
    private final Sampler.ExportProps exportProps;
    private final ViewerSocketConnection socket;
    private boolean closed;
    private final long socketOpenTime;
    private long lastPing;
    private String lastPayloadId;
    
    public ViewerSocket(final SparkPlatform platform, final BytesocksClient client, final Sampler.ExportProps exportProps) throws Exception {
        this.closed = false;
        this.socketOpenTime = System.currentTimeMillis();
        this.lastPing = 0L;
        this.lastPayloadId = null;
        this.platform = platform;
        this.exportProps = exportProps;
        this.socket = new ViewerSocketConnection(platform, client, this);
    }
    
    private void log(final String message) {
        this.platform.getPlugin().log(Level.INFO, "[Viewer - " + this.socket.getChannelId() + "] " + message);
    }
    
    public SparkSamplerProtos.SocketChannelInfo getPayload() {
        return (SparkSamplerProtos.SocketChannelInfo)SparkSamplerProtos.SocketChannelInfo.newBuilder().setChannelId(this.socket.getChannelId()).setPublicKey(ByteString.copyFrom(this.platform.getTrustedKeyStore().getLocalPublicKey().getEncoded())).build();
    }
    
    public boolean isOpen() {
        return !this.closed && this.socket.isOpen();
    }
    
    public void processWindowRotate(final AbstractSampler sampler) {
        if (this.closed) {
            return;
        }
        final long time = System.currentTimeMillis();
        if (time - this.socketOpenTime > ViewerSocket.SOCKET_INITIAL_TIMEOUT && time - this.lastPing > ViewerSocket.SOCKET_ESTABLISHED_TIMEOUT) {
            this.log("No clients have pinged for 30s, closing socket");
            this.close();
            return;
        }
        if (this.lastPing == 0L) {
            return;
        }
        try {
            final SparkSamplerProtos.SamplerData samplerData = sampler.toProto(this.platform, this.exportProps);
            final String key = this.platform.getBytebinClient().postContent((AbstractMessageLite<?, ?>)samplerData, "application/x-spark-sampler", "live").key();
            this.sendUpdatedSamplerData(key);
        }
        catch (final Exception e) {
            this.platform.getPlugin().log(Level.WARNING, "Error whilst sending updated sampler data to the socket", e);
        }
    }
    
    public void processSamplerStopped(final AbstractSampler sampler) {
        if (this.closed) {
            return;
        }
        this.close();
    }
    
    @Override
    public void close() {
        this.socket.sendPacket(builder -> builder.setServerPong((SparkWebSocketProtos.ServerPong)SparkWebSocketProtos.ServerPong.newBuilder().setOk(false).build()));
        this.socket.close();
        this.closed = true;
    }
    
    @Override
    public boolean isKeyTrusted(final PublicKey publicKey) {
        return this.platform.getTrustedKeyStore().isKeyTrusted(publicKey);
    }
    
    public void sendClientTrustedMessage(final String clientId) {
        this.socket.sendPacket(builder -> builder.setServerConnectResponse((SparkWebSocketProtos.ServerConnectResponse)SparkWebSocketProtos.ServerConnectResponse.newBuilder().setClientId(clientId).setState(SparkWebSocketProtos.ServerConnectResponse.State.ACCEPTED).build()));
    }
    
    public void sendUpdatedSamplerData(final String payloadId) {
        this.socket.sendPacket(builder -> builder.setServerUpdateSampler((SparkWebSocketProtos.ServerUpdateSamplerData)SparkWebSocketProtos.ServerUpdateSamplerData.newBuilder().setPayloadId(payloadId).build()));
        this.lastPayloadId = payloadId;
    }
    
    public void sendUpdatedStatistics(final SparkProtos.PlatformStatistics platform, final SparkProtos.SystemStatistics system) {
        this.socket.sendPacket(builder -> builder.setServerUpdateStatistics((SparkWebSocketProtos.ServerUpdateStatistics)SparkWebSocketProtos.ServerUpdateStatistics.newBuilder().setPlatform(platform).setSystem(system).build()));
    }
    
    @Override
    public void onPacket(final SparkWebSocketProtos.PacketWrapper packet, final boolean verified, final PublicKey publicKey) throws Exception {
        switch (ViewerSocket.ViewerSocket$1.$SwitchMap$me$lucko$spark$proto$SparkWebSocketProtos$PacketWrapper$PacketCase[packet.getPacketCase().ordinal()]) {
            case 1: {
                this.onClientPing(packet.getClientPing(), publicKey);
                break;
            }
            case 2: {
                this.onClientConnect(packet.getClientConnect(), verified, publicKey);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unexpected packet: " + packet.getPacketCase());
            }
        }
    }
    
    private void onClientPing(final SparkWebSocketProtos.ClientPing packet, final PublicKey publicKey) {
        this.lastPing = System.currentTimeMillis();
        this.socket.sendPacket(builder -> builder.setServerPong((SparkWebSocketProtos.ServerPong)SparkWebSocketProtos.ServerPong.newBuilder().setOk(!this.closed).setData(packet.getData()).build()));
    }
    
    private void onClientConnect(final SparkWebSocketProtos.ClientConnect packet, final boolean verified, final PublicKey publicKey) {
        if (publicKey == null) {
            throw new IllegalStateException("Missing public key");
        }
        this.lastPing = System.currentTimeMillis();
        final String clientId = packet.getClientId();
        this.log("Client connected: clientId=" + clientId + ", keyhash=" + hashPublicKey(publicKey) + ", desc=" + packet.getDescription());
        final SparkWebSocketProtos.ServerConnectResponse.Builder resp = SparkWebSocketProtos.ServerConnectResponse.newBuilder().setClientId(clientId).setSettings((SparkWebSocketProtos.ServerConnectResponse.Settings)SparkWebSocketProtos.ServerConnectResponse.Settings.newBuilder().setSamplerInterval(60).setStatisticsInterval(10).build());
        if (this.lastPayloadId != null) {
            resp.setLastPayloadId(this.lastPayloadId);
        }
        if (this.closed) {
            resp.setState(SparkWebSocketProtos.ServerConnectResponse.State.REJECTED);
        }
        else if (verified) {
            resp.setState(SparkWebSocketProtos.ServerConnectResponse.State.ACCEPTED);
        }
        else {
            resp.setState(SparkWebSocketProtos.ServerConnectResponse.State.UNTRUSTED);
            this.platform.getTrustedKeyStore().addPendingKey(clientId, publicKey);
        }
        this.socket.sendPacket(builder -> builder.setServerConnectResponse((SparkWebSocketProtos.ServerConnectResponse)resp.build()));
    }
    
    private static String hashPublicKey(final PublicKey publicKey) {
        return (publicKey == null) ? "null" : Integer.toHexString(publicKey.hashCode());
    }
    
    static {
        SOCKET_INITIAL_TIMEOUT = TimeUnit.SECONDS.toMillis(60L);
        SOCKET_ESTABLISHED_TIMEOUT = TimeUnit.SECONDS.toMillis(30L);
    }
}
