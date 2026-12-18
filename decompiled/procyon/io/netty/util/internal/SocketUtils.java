// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.internal;

import java.util.Collection;
import java.util.Collections;
import java.net.SocketException;
import java.net.NetworkInterface;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.net.InetAddress;
import java.security.PrivilegedAction;
import java.net.ServerSocket;
import java.nio.channels.DatagramChannel;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.security.PrivilegedActionException;
import java.io.IOException;
import java.security.PrivilegedExceptionAction;
import java.security.AccessController;
import java.net.SocketAddress;
import java.net.Socket;
import java.util.Enumeration;

public final class SocketUtils
{
    private static final Enumeration<Object> EMPTY;
    
    private SocketUtils() {
    }
    
    private static <T> Enumeration<T> empty() {
        return (Enumeration<T>)SocketUtils.EMPTY;
    }
    
    public static void connect(final Socket socket, final SocketAddress remoteAddress, final int timeout) throws IOException {
        try {
            AccessController.doPrivileged((PrivilegedExceptionAction<Object>)new SocketUtils.SocketUtils$1(socket, remoteAddress, timeout));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static void bind(final Socket socket, final SocketAddress bindpoint) throws IOException {
        try {
            AccessController.doPrivileged((PrivilegedExceptionAction<Object>)new SocketUtils.SocketUtils$2(socket, bindpoint));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static boolean connect(final SocketChannel socketChannel, final SocketAddress remoteAddress) throws IOException {
        try {
            return AccessController.doPrivileged((PrivilegedExceptionAction<Boolean>)new SocketUtils.SocketUtils$3(socketChannel, remoteAddress));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static void bind(final SocketChannel socketChannel, final SocketAddress address) throws IOException {
        try {
            AccessController.doPrivileged((PrivilegedExceptionAction<Object>)new SocketUtils.SocketUtils$4(socketChannel, address));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static SocketChannel accept(final ServerSocketChannel serverSocketChannel) throws IOException {
        try {
            return AccessController.doPrivileged((PrivilegedExceptionAction<SocketChannel>)new SocketUtils.SocketUtils$5(serverSocketChannel));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static void bind(final DatagramChannel networkChannel, final SocketAddress address) throws IOException {
        try {
            AccessController.doPrivileged((PrivilegedExceptionAction<Object>)new SocketUtils.SocketUtils$6(networkChannel, address));
        }
        catch (final PrivilegedActionException e) {
            throw (IOException)e.getCause();
        }
    }
    
    public static SocketAddress localSocketAddress(final ServerSocket socket) {
        return AccessController.doPrivileged((PrivilegedAction<SocketAddress>)new SocketUtils.SocketUtils$7(socket));
    }
    
    public static InetAddress addressByName(final String hostname) throws UnknownHostException {
        try {
            return AccessController.doPrivileged((PrivilegedExceptionAction<InetAddress>)new SocketUtils.SocketUtils$8(hostname));
        }
        catch (final PrivilegedActionException e) {
            throw (UnknownHostException)e.getCause();
        }
    }
    
    public static InetAddress[] allAddressesByName(final String hostname) throws UnknownHostException {
        try {
            return AccessController.doPrivileged((PrivilegedExceptionAction<InetAddress[]>)new SocketUtils.SocketUtils$9(hostname));
        }
        catch (final PrivilegedActionException e) {
            throw (UnknownHostException)e.getCause();
        }
    }
    
    public static InetSocketAddress socketAddress(final String hostname, final int port) {
        return AccessController.doPrivileged((PrivilegedAction<InetSocketAddress>)new SocketUtils.SocketUtils$10(hostname, port));
    }
    
    public static Enumeration<InetAddress> addressesFromNetworkInterface(final NetworkInterface intf) {
        final Enumeration<InetAddress> addresses = AccessController.doPrivileged((PrivilegedAction<Enumeration<InetAddress>>)new PrivilegedAction<Enumeration<InetAddress>>() {
            @Override
            public Enumeration<InetAddress> run() {
                return intf.getInetAddresses();
            }
        });
        if (addresses == null) {
            return empty();
        }
        return addresses;
    }
    
    public static InetAddress loopbackAddress() {
        return AccessController.doPrivileged((PrivilegedAction<InetAddress>)new SocketUtils.SocketUtils$12());
    }
    
    public static byte[] hardwareAddressFromNetworkInterface(final NetworkInterface intf) throws SocketException {
        try {
            return AccessController.doPrivileged((PrivilegedExceptionAction<byte[]>)new PrivilegedExceptionAction<byte[]>() {
                @Override
                public byte[] run() throws SocketException {
                    return intf.getHardwareAddress();
                }
            });
        }
        catch (final PrivilegedActionException e) {
            throw (SocketException)e.getCause();
        }
    }
    
    static {
        EMPTY = Collections.enumeration(Collections.emptyList());
    }
}
