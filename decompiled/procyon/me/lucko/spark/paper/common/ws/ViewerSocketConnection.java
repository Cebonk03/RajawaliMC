// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.ws;

import java.security.PublicKey;
import java.io.IOException;
import java.util.Base64;
import java.security.Signature;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import java.util.function.Consumer;
import me.lucko.spark.paper.proto.SparkWebSocketProtos;
import java.util.logging.Level;
import java.security.PrivateKey;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.lib.bytesocks.BytesocksClient;

public class ViewerSocketConnection implements BytesocksClient.Listener, AutoCloseable
{
    public static final int VERSION_1 = 1;
    public static final CryptoAlgorithm CRYPTO;
    private final SparkPlatform platform;
    private final Listener listener;
    private final PrivateKey privateKey;
    private final BytesocksClient.Socket socket;
    
    public ViewerSocketConnection(final SparkPlatform platform, final BytesocksClient client, final Listener listener) throws Exception {
        this.platform = platform;
        this.listener = listener;
        this.privateKey = platform.getTrustedKeyStore().getLocalPrivateKey();
        this.socket = client.createAndConnect(this);
    }
    
    public String getChannelId() {
        return this.socket.channelId();
    }
    
    public boolean isOpen() {
        return this.socket.isOpen();
    }
    
    @Override
    public void onText(final String data) {
        try {
            final SparkWebSocketProtos.RawPacket packet = this.decodeRawPacket(data);
            this.handleRawPacket(packet);
        }
        catch (final Exception e) {
            this.platform.getPlugin().log(Level.WARNING, "Exception occurred while reading data from the socket", e);
        }
    }
    
    @Override
    public void onError(final Throwable error) {
        this.platform.getPlugin().log(Level.INFO, "Socket error: " + error.getClass().getName() + " " + error.getMessage(), error);
    }
    
    @Override
    public void onClose(final int statusCode, final String reason) {
    }
    
    public void sendPacket(final Consumer<SparkWebSocketProtos.PacketWrapper.Builder> packetBuilder) {
        final SparkWebSocketProtos.PacketWrapper.Builder builder = SparkWebSocketProtos.PacketWrapper.newBuilder();
        packetBuilder.accept(builder);
        final SparkWebSocketProtos.PacketWrapper wrapper = (SparkWebSocketProtos.PacketWrapper)builder.build();
        try {
            this.sendPacket(wrapper);
        }
        catch (final Exception e) {
            this.platform.getPlugin().log(Level.WARNING, "Exception occurred while sending data to the socket", e);
        }
    }
    
    private void sendPacket(final SparkWebSocketProtos.PacketWrapper packet) throws Exception {
        final ByteString msg = packet.toByteString();
        final Signature sign = ViewerSocketConnection.CRYPTO.createSignature();
        sign.initSign(this.privateKey);
        sign.update(msg.asReadOnlyByteBuffer());
        final byte[] signature = sign.sign();
        this.sendRawPacket((SparkWebSocketProtos.RawPacket)SparkWebSocketProtos.RawPacket.newBuilder().setVersion(1).setSignature(ByteString.copyFrom(signature)).setMessage(msg).build());
    }
    
    private void sendRawPacket(final SparkWebSocketProtos.RawPacket packet) throws IOException {
        final byte[] buf = packet.toByteArray();
        final String encoded = Base64.getEncoder().encodeToString(buf);
        this.socket.send(encoded);
    }
    
    private SparkWebSocketProtos.RawPacket decodeRawPacket(final String data) throws IOException {
        final byte[] buf = Base64.getDecoder().decode(data);
        return SparkWebSocketProtos.RawPacket.parseFrom(buf);
    }
    
    private void handleRawPacket(final SparkWebSocketProtos.RawPacket packet) throws Exception {
        final int version = packet.getVersion();
        if (version != 1) {
            throw new IllegalArgumentException("Unsupported packet version " + version);
        }
        final ByteString message = packet.getMessage();
        final PublicKey publicKey = ViewerSocketConnection.CRYPTO.decodePublicKey(packet.getPublicKey());
        final ByteString signature = packet.getSignature();
        boolean verified = false;
        if (signature != null && publicKey != null && this.listener.isKeyTrusted(publicKey)) {
            final Signature sign = ViewerSocketConnection.CRYPTO.createSignature();
            sign.initVerify(publicKey);
            sign.update(message.asReadOnlyByteBuffer());
            verified = sign.verify(signature.toByteArray());
        }
        final SparkWebSocketProtos.PacketWrapper wrapper = SparkWebSocketProtos.PacketWrapper.parseFrom(message);
        this.listener.onPacket(wrapper, verified, publicKey);
    }
    
    @Override
    public void close() {
        this.socket.close(1001, "spark plugin disconnected");
    }
    
    static {
        CRYPTO = CryptoAlgorithm.RSA2048;
    }
    
    public interface Listener
    {
        boolean isKeyTrusted(final PublicKey p0);
        
        void onPacket(final SparkWebSocketProtos.PacketWrapper p0, final boolean p1, final PublicKey p2) throws Exception;
    }
}
