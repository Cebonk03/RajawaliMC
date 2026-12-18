// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelOption;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import io.netty.channel.Channel;
import java.nio.ByteBuffer;
import io.netty.channel.socket.ServerSocketChannelConfig;
import io.netty.channel.socket.ServerSocketChannel;

public final class IoUringServerSocketChannel extends AbstractIoUringServerChannel implements ServerSocketChannel
{
    private final IoUringServerSocketChannelConfig config;
    
    public IoUringServerSocketChannel() {
        super(LinuxSocket.newSocketStream(), false);
        this.config = new IoUringServerSocketChannelConfig(this);
    }
    
    @Override
    public ServerSocketChannelConfig config() {
        return this.config;
    }
    
    @Override
    Channel newChildChannel(final int fd, final ByteBuffer acceptedAddressMemory) {
        final IoUringIoHandler handler = this.registration().attachment();
        final LinuxSocket socket = new LinuxSocket(fd);
        if (acceptedAddressMemory != null) {
            InetSocketAddress address;
            if (socket.isIpv6()) {
                final byte[] ipv6Array = handler.inet6AddressArray();
                final byte[] ipv4Array = handler.inet4AddressArray();
                address = SockaddrIn.getIPv6(acceptedAddressMemory, ipv6Array, ipv4Array);
            }
            else {
                final byte[] addressArray = handler.inet4AddressArray();
                address = SockaddrIn.getIPv4(acceptedAddressMemory, addressArray);
            }
            return new IoUringSocketChannel(this, new LinuxSocket(fd), address);
        }
        return new IoUringSocketChannel(this, new LinuxSocket(fd));
    }
    
    @Override
    public InetSocketAddress remoteAddress() {
        return (InetSocketAddress)super.remoteAddress();
    }
    
    @Override
    public InetSocketAddress localAddress() {
        return (InetSocketAddress)super.localAddress();
    }
    
    public void doBind(final SocketAddress localAddress) throws Exception {
        super.doBind(localAddress);
        if (IoUring.isTcpFastOpenServerSideAvailable()) {
            final Integer fastOpen = this.config().getOption(ChannelOption.TCP_FASTOPEN);
            if (fastOpen != null && fastOpen > 0) {
                this.socket.setTcpFastOpen(fastOpen);
            }
        }
        this.socket.listen(this.config.getBacklog());
        this.active = true;
    }
}
