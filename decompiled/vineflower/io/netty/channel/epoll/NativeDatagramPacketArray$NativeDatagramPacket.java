package io.netty.channel.epoll;

import io.netty.buffer.ByteBuf;
import io.netty.channel.socket.DatagramPacket;
import io.netty.channel.unix.NativeInetAddress;
import io.netty.channel.unix.SegmentedDatagramPacket;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;

public final class NativeDatagramPacketArray$NativeDatagramPacket {
   private long memoryAddress;
   private int count;
   private final byte[] senderAddr;
   private int senderAddrLen;
   private int senderScopeId;
   private int senderPort;
   private final byte[] recipientAddr;
   private int recipientAddrLen;
   private int recipientScopeId;
   private int recipientPort;
   private int segmentSize;

   public NativeDatagramPacketArray$NativeDatagramPacket(NativeDatagramPacketArray this$0) {
      this.this$0 = this$0;
      this.senderAddr = new byte[16];
      this.recipientAddr = new byte[16];
   }

   private void init(long memoryAddress, int count, int segmentSize, InetSocketAddress recipient) {
      this.memoryAddress = memoryAddress;
      this.count = count;
      this.segmentSize = segmentSize;
      this.senderScopeId = 0;
      this.senderPort = -1;
      this.senderAddrLen = 0;
      if (recipient == null) {
         this.recipientScopeId = 0;
         this.recipientPort = 0;
         this.recipientAddrLen = 0;
      } else {
         InetAddress address = recipient.getAddress();
         if (address instanceof Inet6Address) {
            System.arraycopy(address.getAddress(), 0, this.recipientAddr, 0, this.recipientAddr.length);
            this.recipientScopeId = ((Inet6Address)address).getScopeId();
         } else {
            NativeInetAddress.copyIpv4MappedIpv6Address(address.getAddress(), this.recipientAddr);
            this.recipientScopeId = 0;
         }

         this.recipientAddrLen = this.recipientAddr.length;
         this.recipientPort = recipient.getPort();
      }
   }

   boolean hasSender() {
      return this.senderPort >= 0;
   }

   DatagramPacket newDatagramPacket(ByteBuf buffer, InetSocketAddress recipient) throws UnknownHostException {
      InetSocketAddress sender = NativeDatagramPacketArray.access$600(
         this.senderAddr, this.senderAddrLen, this.senderPort, this.senderScopeId, NativeDatagramPacketArray.access$500(this.this$0)
      );
      if (this.recipientAddrLen != 0) {
         recipient = NativeDatagramPacketArray.access$600(
            this.recipientAddr, this.recipientAddrLen, this.recipientPort, this.recipientScopeId, NativeDatagramPacketArray.access$500(this.this$0)
         );
      }

      ByteBuf slice = buffer.retainedSlice(buffer.readerIndex(), this.count);
      return this.segmentSize > 0 ? new SegmentedDatagramPacket(slice, this.segmentSize, recipient, sender) : new DatagramPacket(slice, recipient, sender);
   }
}
