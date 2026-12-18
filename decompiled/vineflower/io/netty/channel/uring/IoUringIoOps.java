package io.netty.channel.uring;

import io.netty.channel.IoOps;

public final class IoUringIoOps implements IoOps {
   private final byte opcode;
   private final byte flags;
   private final short ioPrio;
   private final int fd;
   private final long union1;
   private final long union2;
   private final int len;
   private final int union3;
   private final short data;
   private final short personality;
   private final short union4;
   private final int union5;
   private final long union6;

   public IoUringIoOps(
      byte opcode,
      byte flags,
      short ioPrio,
      int fd,
      long union1,
      long union2,
      int len,
      int union3,
      short data,
      short union4,
      short personality,
      int union5,
      long union6
   ) {
      this.opcode = opcode;
      this.flags = flags;
      this.ioPrio = ioPrio;
      this.fd = fd;
      this.union1 = union1;
      this.union2 = union2;
      this.len = len;
      this.union3 = union3;
      this.data = data;
      this.union4 = union4;
      this.personality = personality;
      this.union5 = union5;
      this.union6 = union6;
   }

   byte opcode() {
      return this.opcode;
   }

   byte flags() {
      return this.flags;
   }

   short ioPrio() {
      return this.ioPrio;
   }

   int fd() {
      return this.fd;
   }

   long union1() {
      return this.union1;
   }

   long union2() {
      return this.union2;
   }

   int len() {
      return this.len;
   }

   int union3() {
      return this.union3;
   }

   short data() {
      return this.data;
   }

   short personality() {
      return this.personality;
   }

   short union4() {
      return this.union4;
   }

   int union5() {
      return this.union5;
   }

   long union6() {
      return this.union6;
   }

   @Override
   public String toString() {
      return "IOUringIoOps{opcode="
         + this.opcode
         + ", flags="
         + this.flags
         + ", ioPrio="
         + this.ioPrio
         + ", fd="
         + this.fd
         + ", union1="
         + this.union1
         + ", union2="
         + this.union2
         + ", len="
         + this.len
         + ", union3="
         + this.union3
         + ", data="
         + this.data
         + ", union4="
         + this.union4
         + ", personality="
         + this.personality
         + ", union5="
         + this.union5
         + ", union6="
         + this.union6
         + "}";
   }

   static IoUringIoOps newAsyncCancel(byte flags, long userData, short data) {
      return new IoUringIoOps((byte)14, flags, (short)0, -1, 0L, userData, 0, 0, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newClose(int fd, byte flags, short data) {
      return new IoUringIoOps((byte)19, flags, (short)0, fd, 0L, 0L, 0, 0, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newPollAdd(int fd, byte flags, int mask, int len, short data) {
      return new IoUringIoOps((byte)6, flags, (short)0, fd, 0L, 0L, len, mask, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newSendmsg(int fd, byte flags, int msgFlags, long address, short data) {
      return new IoUringIoOps((byte)9, flags, (short)0, fd, 0L, address, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newConnect(int fd, byte flags, long remoteMemoryAddress, short data) {
      return newConnect(fd, flags, remoteMemoryAddress, Native.SIZEOF_SOCKADDR_STORAGE, data);
   }

   static IoUringIoOps newConnect(int fd, byte flags, long remoteMemoryAddress, int addrLen, short data) {
      return new IoUringIoOps((byte)16, flags, (short)0, fd, addrLen, remoteMemoryAddress, 0, 0, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newAccept(
      int fd, byte flags, int acceptFlags, short ioPrio, long acceptedAddressMemoryAddress, long acceptedAddressLengthMemoryAddress, short data
   ) {
      return new IoUringIoOps(
         (byte)13, flags, ioPrio, fd, acceptedAddressLengthMemoryAddress, acceptedAddressMemoryAddress, 0, acceptFlags, data, (short)0, (short)0, 0, 0L
      );
   }

   static IoUringIoOps newWritev(int fd, byte flags, int writevFlags, long memoryAddress, int length, short data) {
      return new IoUringIoOps((byte)2, flags, (short)0, fd, 0L, memoryAddress, length, writevFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newWrite(int fd, byte flags, int writeFlags, long memoryAddress, int length, short data) {
      return new IoUringIoOps((byte)23, flags, (short)0, fd, 0L, memoryAddress, length, writeFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newRecv(int fd, byte flags, short ioPrio, int recvFlags, long memoryAddress, int length, short data) {
      return newRecv(fd, flags, ioPrio, recvFlags, memoryAddress, length, data, (short)0);
   }

   static IoUringIoOps newRecv(int fd, byte flags, short ioPrio, int recvFlags, long memoryAddress, int length, short data, short bid) {
      return new IoUringIoOps((byte)27, flags, ioPrio, fd, 0L, memoryAddress, length, recvFlags, data, bid, (short)0, 0, 0L);
   }

   static IoUringIoOps newSendZc(int fd, long memoryAddress, int length, int flags, short data, int zcFlags) {
      return new IoUringIoOps((byte)47, (byte)0, (byte)zcFlags, fd, 0L, memoryAddress, length, flags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newSendmsgZc(int fd, byte flags, int msgFlags, long address, short data) {
      return new IoUringIoOps((byte)48, flags, (short)0, fd, 0L, address, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newRecvmsg(int fd, byte flags, int msgFlags, long memoryAddress, short data) {
      return new IoUringIoOps((byte)10, flags, (short)0, fd, 0L, memoryAddress, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newSend(int fd, byte flags, int sendFlags, long memoryAddress, int length, short data) {
      return new IoUringIoOps((byte)26, flags, (short)0, fd, 0L, memoryAddress, length, sendFlags, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newShutdown(int fd, byte flags, int how, short data) {
      return new IoUringIoOps((byte)34, flags, (short)0, fd, 0L, 0L, how, 0, data, (short)0, (short)0, 0, 0L);
   }

   static IoUringIoOps newSplice(int fd_in, long off_in, int fd_out, long off_out, int nbytes, int splice_flags, short data) {
      return new IoUringIoOps((byte)30, (byte)0, (short)0, fd_out, off_out, off_in, nbytes, splice_flags, data, (short)0, (short)0, fd_in, 0L);
   }
}
