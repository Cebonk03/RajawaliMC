package io.netty.channel.uring;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.socket.ServerSocketChannel;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.SocketChannelConfig;
import io.netty.channel.unix.Errors;
import io.netty.channel.unix.IovArray;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayDeque;
import java.util.Queue;

public final class IoUringSocketChannel extends AbstractIoUringStreamChannel implements SocketChannel {
   private final IoUringSocketChannelConfig config = new IoUringSocketChannelConfig(this);
   private static final Object ZC_BATCH_MARKER = new Object();

   public IoUringSocketChannel() {
      super(null, LinuxSocket.newSocketStream(), false);
   }

   IoUringSocketChannel(Channel parent, LinuxSocket fd) {
      super(parent, fd, true);
   }

   IoUringSocketChannel(Channel parent, LinuxSocket fd, SocketAddress remote) {
      super(parent, fd, remote);
   }

   @Override
   public ServerSocketChannel parent() {
      return (ServerSocketChannel)super.parent();
   }

   @Override
   public SocketChannelConfig config() {
      return this.config;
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
   protected AbstractIoUringChannel.AbstractUringUnsafe newUnsafe() {
      return new IoUringSocketChannel.IoUringSocketUnsafe();
   }

   private final class IoUringSocketUnsafe extends AbstractIoUringStreamChannel.IoUringStreamUnsafe {
      private Queue<Object> zcWriteQueue;

      private IoUringSocketUnsafe() {
      }

      @Override
      protected int scheduleWriteSingle(Object msg) {
         assert IoUringSocketChannel.this.writeId == 0L;
         if (IoUring.isSendZcSupported() && msg instanceof ByteBuf) {
            ByteBuf buf = (ByteBuf)msg;
            int length = buf.readableBytes();
            if (((IoUringSocketChannelConfig)IoUringSocketChannel.this.config()).shouldWriteZeroCopy(length)) {
               long address = IoUring.memoryAddress(buf) + buf.readerIndex();
               IoUringIoOps ops = IoUringIoOps.newSendZc(
                  IoUringSocketChannel.this.fd().intValue(), address, length, 0, IoUringSocketChannel.this.nextOpsId(), 0
               );
               byte opCode = ops.opcode();
               IoUringSocketChannel.this.writeId = IoUringSocketChannel.this.registration().submit(ops);
               IoUringSocketChannel.this.writeOpCode = opCode;
               if (IoUringSocketChannel.this.writeId == 0L) {
                  return 0;
               }

               return 1;
            }
         }

         return super.scheduleWriteSingle(msg);
      }

      @Override
      protected int scheduleWriteMultiple(ChannelOutboundBuffer in) {
         assert IoUringSocketChannel.this.writeId == 0L;
         if (IoUring.isSendmsgZcSupported()
            && ((IoUringSocketChannelConfig)IoUringSocketChannel.this.config()).shouldWriteZeroCopy((int)in.totalPendingWriteBytes())) {
            IoUringIoHandler handler = IoUringSocketChannel.this.registration().attachment();
            IovArray iovArray = handler.iovArray();
            int offset = iovArray.count();
            iovArray.maxCount(Native.MAX_SKB_FRAGS);

            try {
               in.forEachFlushedMessage(iovArray);
            } catch (Exception e) {
               return this.scheduleWriteSingle(in.current());
            }

            long iovArrayAddress = iovArray.memoryAddress(offset);
            int iovArrayLength = iovArray.count() - offset;
            MsgHdrMemoryArray msgHdrArray = handler.msgHdrMemoryArray();
            MsgHdrMemory hdr = msgHdrArray.nextHdr();
            assert hdr != null;
            hdr.set(iovArrayAddress, iovArrayLength);
            IoUringIoOps ops = IoUringIoOps.newSendmsgZc(
               IoUringSocketChannel.this.fd().intValue(), (byte)0, 0, hdr.address(), IoUringSocketChannel.this.nextOpsId()
            );
            byte opCode = ops.opcode();
            IoUringSocketChannel.this.writeId = IoUringSocketChannel.this.registration().submit(ops);
            IoUringSocketChannel.this.writeOpCode = opCode;
            return IoUringSocketChannel.this.writeId == 0L ? 0 : 1;
         } else {
            return super.scheduleWriteMultiple(in);
         }
      }

      @Override
      boolean writeComplete0(byte op, int res, int flags, short data, int outstanding) {
         ChannelOutboundBuffer channelOutboundBuffer = IoUringSocketChannel.this.unsafe().outboundBuffer();
         return op != 47 && op != 48
            ? super.writeComplete0(op, res, flags, data, outstanding)
            : this.handleWriteCompleteZeroCopy(op, channelOutboundBuffer, res, flags);
      }

      private boolean handleWriteCompleteZeroCopy(byte op, ChannelOutboundBuffer channelOutboundBuffer, int res, int flags) {
         if (res == Native.ERRNO_ECANCELED_NEGATIVE) {
            return true;
         }

         if ((flags & 8) == 0) {
            IoUringSocketChannel.this.writeId = 0L;
            IoUringSocketChannel.this.writeOpCode = 0;
            boolean more = (flags & 2) != 0;
            if (more && this.zcWriteQueue == null) {
               this.zcWriteQueue = new ArrayDeque<>(8);
            }

            if (res >= 0) {
               if (!more) {
                  channelOutboundBuffer.removeBytes(res);
               } else {
                  do {
                     ByteBuf currentBuffer = (ByteBuf)channelOutboundBuffer.current();
                     assert currentBuffer != null;
                     this.zcWriteQueue.add(currentBuffer);
                     currentBuffer.retain();
                     int readable = currentBuffer.readableBytes();
                     int skip = Math.min(readable, res);
                     currentBuffer.skipBytes(skip);
                     channelOutboundBuffer.progress(readable);
                     if (readable <= res) {
                        boolean removed = channelOutboundBuffer.remove();
                        assert removed;
                     }

                     res -= readable;
                  } while (res > 0);

                  this.zcWriteQueue.add(IoUringSocketChannel.ZC_BATCH_MARKER);
               }

               return true;
            }

            try {
               String msg = op == 47 ? "io_uring sendzc" : "io_uring sendmsg_zc";
               int result = Errors.ioResult(msg, res);
               if (more) {
                  try {
                     this.addFlushedToZcWriteQueue(channelOutboundBuffer);
                  } catch (Exception e) {
                     this.handleWriteError(e);
                  }
               }

               if (result == 0) {
                  return false;
               }
            } catch (Throwable cause) {
               if (more) {
                  try {
                     this.addFlushedToZcWriteQueue(channelOutboundBuffer);
                  } catch (Exception e) {
                     cause.addSuppressed(e);
                  }
               }

               this.handleWriteError(cause);
            }
         } else if (this.zcWriteQueue != null) {
            while (true) {
               Object queued = this.zcWriteQueue.remove();
               assert queued != null;
               if (queued == IoUringSocketChannel.ZC_BATCH_MARKER) {
                  break;
               }

               ((ByteBuf)queued).release();
            }
         }

         return true;
      }

      private void addFlushedToZcWriteQueue(ChannelOutboundBuffer channelOutboundBuffer) throws Exception {
         try {
            channelOutboundBuffer.forEachFlushedMessage(m -> {
               if (!(m instanceof ByteBuf)) {
                  return false;
               }

               this.zcWriteQueue.add(m);
               ((ByteBuf)m).retain();
               return true;
            });
         } finally {
            this.zcWriteQueue.add(IoUringSocketChannel.ZC_BATCH_MARKER);
         }
      }

      @Override
      protected boolean canCloseNow0() {
         return (this.zcWriteQueue == null || this.zcWriteQueue.isEmpty()) && super.canCloseNow0();
      }
   }
}
