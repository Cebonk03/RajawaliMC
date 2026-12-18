package io.netty.channel.uring;

import io.netty.channel.ChannelOption;
import io.netty.channel.unix.UnixChannelOption;

public final class IoUringChannelOption<T> extends UnixChannelOption<T> {
   public static final ChannelOption<Boolean> TCP_CORK = valueOf(IoUringChannelOption.class, "TCP_CORK");
   public static final ChannelOption<Long> TCP_NOTSENT_LOWAT = valueOf(IoUringChannelOption.class, "TCP_NOTSENT_LOWAT");
   public static final ChannelOption<Integer> TCP_KEEPIDLE = valueOf(IoUringChannelOption.class, "TCP_KEEPIDLE");
   public static final ChannelOption<Integer> TCP_KEEPINTVL = valueOf(IoUringChannelOption.class, "TCP_KEEPINTVL");
   public static final ChannelOption<Integer> TCP_KEEPCNT = valueOf(IoUringChannelOption.class, "TCP_KEEPCNT");
   public static final ChannelOption<Integer> TCP_USER_TIMEOUT = valueOf(IoUringChannelOption.class, "TCP_USER_TIMEOUT");
   public static final ChannelOption<Boolean> IP_FREEBIND = valueOf("IP_FREEBIND");
   public static final ChannelOption<Boolean> IP_TRANSPARENT = valueOf("IP_TRANSPARENT");
   /** @deprecated */
   public static final ChannelOption<Integer> TCP_FASTOPEN = ChannelOption.TCP_FASTOPEN;
   public static final ChannelOption<Integer> TCP_DEFER_ACCEPT = ChannelOption.valueOf(IoUringChannelOption.class, "TCP_DEFER_ACCEPT");
   public static final ChannelOption<Boolean> TCP_QUICKACK = valueOf(IoUringChannelOption.class, "TCP_QUICKACK");
   public static final ChannelOption<Integer> MAX_DATAGRAM_PAYLOAD_SIZE = valueOf("MAX_DATAGRAM_PAYLOAD_SIZE");
   public static final ChannelOption<Short> IO_URING_BUFFER_GROUP_ID = ChannelOption.valueOf(IoUringChannelOption.class, "IO_URING_BUFFER_GROUP_ID");
   public static final ChannelOption<Integer> IO_URING_WRITE_ZERO_COPY_THRESHOLD = ChannelOption.valueOf(
      IoUringChannelOption.class, "IO_URING_WRITE_ZERO_COPY_THRESHOLD"
   );

   private IoUringChannelOption() {
   }
}
