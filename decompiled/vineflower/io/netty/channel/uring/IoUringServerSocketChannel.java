package io.netty.channel.uring;

import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.ServerSocketChannel;
import io.netty.channel.socket.ServerSocketChannelConfig;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;

public final class IoUringServerSocketChannel extends AbstractIoUringServerChannel implements ServerSocketChannel {
   private final IoUringServerSocketChannelConfig config = new IoUringServerSocketChannelConfig(this);

   public IoUringServerSocketChannel() {
      super(LinuxSocket.newSocketStream(), false);
   }

   @Override
   public ServerSocketChannelConfig config() {
      return this.config;
   }

   @Override
   Channel newChildChannel(int fd, ByteBuffer acceptedAddressMemory) {
      IoUringIoHandler handler = this.registration().attachment();
      LinuxSocket socket = new LinuxSocket(fd);
      if (acceptedAddressMemory != null) {
         InetSocketAddress address;
         if (socket.isIpv6()) {
            byte[] ipv6Array = handler.inet6AddressArray();
            byte[] ipv4Array = handler.inet4AddressArray();
            address = SockaddrIn.getIPv6(acceptedAddressMemory, ipv6Array, ipv4Array);
         } else {
            byte[] addressArray = handler.inet4AddressArray();
            address = SockaddrIn.getIPv4(acceptedAddressMemory, addressArray);
         }

         return new IoUringSocketChannel(this, new LinuxSocket(fd), address);
      } else {
         return new IoUringSocketChannel(this, new LinuxSocket(fd));
      }
   }

   @Override
   public InetSocketAddress remoteAddress() {
      return (InetSocketAddress)super.remoteAddress();
   }

   @Override
   public InetSocketAddress localAddress() {
      return (InetSocketAddress)super.localAddress();
   }

   @Override
   public void doBind(SocketAddress localAddress) throws Exception {
      super.doBind(localAddress);
      if (IoUring.isTcpFastOpenServerSideAvailable()) {
         Integer fastOpen = this.config().getOption(ChannelOption.TCP_FASTOPEN);
         if (fastOpen != null && fastOpen > 0) {
            this.socket.setTcpFastOpen(fastOpen);
         }
      }

      this.socket.listen(this.config.getBacklog());
      this.active = true;
   }
}
