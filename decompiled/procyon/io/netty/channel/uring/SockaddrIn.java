// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import java.nio.ByteOrder;
import io.netty.util.internal.PlatformDependent;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import io.netty.channel.unix.DomainSocketAddress;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;

final class SockaddrIn
{
    static final byte[] IPV4_MAPPED_IPV6_PREFIX;
    static final int IPV4_ADDRESS_LENGTH = 4;
    static final int IPV6_ADDRESS_LENGTH = 16;
    static final byte[] SOCKADDR_IN6_EMPTY_ARRAY;
    static final byte[] SOCKADDR_IN_EMPTY_ARRAY;
    
    private SockaddrIn() {
    }
    
    static int set(final boolean ipv6, final ByteBuffer memory, final InetSocketAddress address) {
        if (ipv6) {
            return setIPv6(memory, address.getAddress(), address.getPort());
        }
        return setIPv4(memory, address.getAddress(), address.getPort());
    }
    
    static int setIPv4(final ByteBuffer memory, final InetAddress address, final int port) {
        final int position = memory.position();
        memory.mark();
        try {
            memory.put(SockaddrIn.SOCKADDR_IN_EMPTY_ARRAY);
            memory.putShort(position + Native.SOCKADDR_IN_OFFSETOF_SIN_FAMILY, Native.AF_INET);
            memory.putShort(position + Native.SOCKADDR_IN_OFFSETOF_SIN_PORT, handleNetworkOrder(memory.order(), (short)port));
            final byte[] bytes = address.getAddress();
            int offset = 0;
            if (bytes.length == 16) {
                offset = SockaddrIn.IPV4_MAPPED_IPV6_PREFIX.length;
            }
            assert bytes.length == offset + 4;
            memory.position(position + Native.SOCKADDR_IN_OFFSETOF_SIN_ADDR + Native.IN_ADDRESS_OFFSETOF_S_ADDR);
            memory.put(bytes, offset, 4);
            return Native.SIZEOF_SOCKADDR_IN;
        }
        finally {
            memory.reset();
        }
    }
    
    static int setIPv6(final ByteBuffer memory, final InetAddress address, final int port) {
        final int position = memory.position();
        memory.mark();
        try {
            memory.put(SockaddrIn.SOCKADDR_IN6_EMPTY_ARRAY);
            memory.putShort(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_FAMILY, Native.AF_INET6);
            memory.putShort(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_PORT, handleNetworkOrder(memory.order(), (short)port));
            final byte[] bytes = address.getAddress();
            final int offset = Native.SOCKADDR_IN6_OFFSETOF_SIN6_ADDR + Native.IN6_ADDRESS_OFFSETOF_S6_ADDR;
            if (bytes.length == 4) {
                memory.position(position + offset);
                memory.put(SockaddrIn.IPV4_MAPPED_IPV6_PREFIX);
                memory.put(bytes, 0, 4);
            }
            else {
                memory.position(position + offset);
                memory.put(bytes, 0, 16);
                memory.putInt(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_SCOPE_ID, ((Inet6Address)address).getScopeId());
            }
            return Native.SIZEOF_SOCKADDR_IN6;
        }
        finally {
            memory.reset();
        }
    }
    
    static int setUds(final ByteBuffer memory, final DomainSocketAddress address) {
        final byte[] path = address.path().getBytes(StandardCharsets.UTF_8);
        if (path.length + 1 > Native.MAX_SUN_PATH_LEN) {
            throw new IllegalArgumentException("path too long: " + address.path());
        }
        final int position = memory.position();
        memory.mark();
        try {
            memory.putShort(position + Native.SOCKADDR_UN_OFFSETOF_SUN_FAMILY, Native.AF_UNIX);
            memory.position(position + Native.SOCKADDR_UN_OFFSETOF_SUN_PATH);
            memory.put(path);
            memory.put((byte)0);
            return Native.SIZEOF_SOCKADDR_UN;
        }
        finally {
            memory.reset();
        }
    }
    
    static InetSocketAddress getIPv4(final ByteBuffer memory, final byte[] tmpArray) {
        assert tmpArray.length == 4;
        final int position = memory.position();
        memory.mark();
        try {
            final int port = handleNetworkOrder(memory.order(), memory.getShort(position + Native.SOCKADDR_IN_OFFSETOF_SIN_PORT)) & 0xFFFF;
            memory.position(position + Native.SOCKADDR_IN_OFFSETOF_SIN_ADDR + Native.IN_ADDRESS_OFFSETOF_S_ADDR);
            memory.get(tmpArray);
            try {
                return new InetSocketAddress(InetAddress.getByAddress(tmpArray), port);
            }
            catch (final UnknownHostException ignore) {
                return null;
            }
        }
        finally {
            memory.reset();
        }
    }
    
    static InetSocketAddress getIPv6(final ByteBuffer memory, final byte[] ipv6Array, final byte[] ipv4Array) {
        assert ipv6Array.length == 16;
        assert ipv4Array.length == 4;
        final int position = memory.position();
        memory.mark();
        try {
            final int port = handleNetworkOrder(memory.order(), memory.getShort(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_PORT)) & 0xFFFF;
            memory.position(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_ADDR + Native.IN6_ADDRESS_OFFSETOF_S6_ADDR);
            memory.get(ipv6Array);
            if (PlatformDependent.equals(ipv6Array, 0, SockaddrIn.IPV4_MAPPED_IPV6_PREFIX, 0, SockaddrIn.IPV4_MAPPED_IPV6_PREFIX.length)) {
                System.arraycopy(ipv6Array, SockaddrIn.IPV4_MAPPED_IPV6_PREFIX.length, ipv4Array, 0, 4);
                try {
                    return new InetSocketAddress(InetAddress.getByAddress(ipv4Array), port);
                }
                catch (final UnknownHostException ignore) {
                    return null;
                }
            }
            final int scopeId = memory.getInt(position + Native.SOCKADDR_IN6_OFFSETOF_SIN6_SCOPE_ID);
            try {
                return new InetSocketAddress(Inet6Address.getByAddress(null, ipv6Array, scopeId), port);
            }
            catch (final UnknownHostException ignore2) {
                return null;
            }
        }
        finally {
            memory.reset();
        }
    }
    
    static boolean hasPortIpv4(final ByteBuffer memory) {
        final int port = memory.getShort(memory.position() + Native.SOCKADDR_IN_OFFSETOF_SIN_PORT) & 0xFFFF;
        return port > 0;
    }
    
    static boolean hasPortIpv6(final ByteBuffer memory) {
        final int port = memory.getShort(memory.position() + Native.SOCKADDR_IN6_OFFSETOF_SIN6_PORT) & 0xFFFF;
        return port > 0;
    }
    
    private static short handleNetworkOrder(final ByteOrder order, final short v) {
        return (order != ByteOrder.nativeOrder()) ? v : Short.reverseBytes(v);
    }
    
    static {
        IPV4_MAPPED_IPV6_PREFIX = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -1, -1 };
        SOCKADDR_IN6_EMPTY_ARRAY = new byte[Native.SIZEOF_SOCKADDR_IN6];
        SOCKADDR_IN_EMPTY_ARRAY = new byte[Native.SIZEOF_SOCKADDR_IN];
    }
}
