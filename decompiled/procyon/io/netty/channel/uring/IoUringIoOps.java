// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.channel.IoOps;

public final class IoUringIoOps implements IoOps
{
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
    
    public IoUringIoOps(final byte opcode, final byte flags, final short ioPrio, final int fd, final long union1, final long union2, final int len, final int union3, final short data, final short union4, final short personality, final int union5, final long union6) {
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
        return "IOUringIoOps{opcode=" + this.opcode + ", flags=" + this.flags + ", ioPrio=" + this.ioPrio + ", fd=" + this.fd + ", union1=" + this.union1 + ", union2=" + this.union2 + ", len=" + this.len + ", union3=" + this.union3 + ", data=" + this.data + ", union4=" + this.union4 + ", personality=" + this.personality + ", union5=" + this.union5 + ", union6=" + this.union6;
    }
    
    static IoUringIoOps newAsyncCancel(final byte flags, final long userData, final short data) {
        return new IoUringIoOps((byte)14, flags, (short)0, -1, 0L, userData, 0, 0, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newClose(final int fd, final byte flags, final short data) {
        return new IoUringIoOps((byte)19, flags, (short)0, fd, 0L, 0L, 0, 0, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newPollAdd(final int fd, final byte flags, final int mask, final int len, final short data) {
        return new IoUringIoOps((byte)6, flags, (short)0, fd, 0L, 0L, len, mask, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newSendmsg(final int fd, final byte flags, final int msgFlags, final long address, final short data) {
        return new IoUringIoOps((byte)9, flags, (short)0, fd, 0L, address, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newConnect(final int fd, final byte flags, final long remoteMemoryAddress, final short data) {
        return newConnect(fd, flags, remoteMemoryAddress, Native.SIZEOF_SOCKADDR_STORAGE, data);
    }
    
    static IoUringIoOps newConnect(final int fd, final byte flags, final long remoteMemoryAddress, final int addrLen, final short data) {
        return new IoUringIoOps((byte)16, flags, (short)0, fd, addrLen, remoteMemoryAddress, 0, 0, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newAccept(final int fd, final byte flags, final int acceptFlags, final short ioPrio, final long acceptedAddressMemoryAddress, final long acceptedAddressLengthMemoryAddress, final short data) {
        return new IoUringIoOps((byte)13, flags, ioPrio, fd, acceptedAddressLengthMemoryAddress, acceptedAddressMemoryAddress, 0, acceptFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newWritev(final int fd, final byte flags, final int writevFlags, final long memoryAddress, final int length, final short data) {
        return new IoUringIoOps((byte)2, flags, (short)0, fd, 0L, memoryAddress, length, writevFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newWrite(final int fd, final byte flags, final int writeFlags, final long memoryAddress, final int length, final short data) {
        return new IoUringIoOps((byte)23, flags, (short)0, fd, 0L, memoryAddress, length, writeFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newRecv(final int fd, final byte flags, final short ioPrio, final int recvFlags, final long memoryAddress, final int length, final short data) {
        return newRecv(fd, flags, ioPrio, recvFlags, memoryAddress, length, data, (short)0);
    }
    
    static IoUringIoOps newRecv(final int fd, final byte flags, final short ioPrio, final int recvFlags, final long memoryAddress, final int length, final short data, final short bid) {
        return new IoUringIoOps((byte)27, flags, ioPrio, fd, 0L, memoryAddress, length, recvFlags, data, bid, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newSendZc(final int fd, final long memoryAddress, final int length, final int flags, final short data, final int zcFlags) {
        return new IoUringIoOps((byte)47, (byte)0, (byte)zcFlags, fd, 0L, memoryAddress, length, flags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newSendmsgZc(final int fd, final byte flags, final int msgFlags, final long address, final short data) {
        return new IoUringIoOps((byte)48, flags, (short)0, fd, 0L, address, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newRecvmsg(final int fd, final byte flags, final int msgFlags, final long memoryAddress, final short data) {
        return new IoUringIoOps((byte)10, flags, (short)0, fd, 0L, memoryAddress, 1, msgFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newSend(final int fd, final byte flags, final int sendFlags, final long memoryAddress, final int length, final short data) {
        return new IoUringIoOps((byte)26, flags, (short)0, fd, 0L, memoryAddress, length, sendFlags, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newShutdown(final int fd, final byte flags, final int how, final short data) {
        return new IoUringIoOps((byte)34, flags, (short)0, fd, 0L, 0L, how, 0, data, (short)0, (short)0, 0, 0L);
    }
    
    static IoUringIoOps newSplice(final int fd_in, final long off_in, final int fd_out, final long off_out, final int nbytes, final int splice_flags, final short data) {
        return new IoUringIoOps((byte)30, (byte)0, (short)0, fd_out, off_out, off_in, nbytes, splice_flags, data, (short)0, (short)0, fd_in, 0L);
    }
}
