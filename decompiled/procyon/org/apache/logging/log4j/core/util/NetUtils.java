// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.ArrayList;
import java.util.List;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.net.URISyntaxException;
import java.net.MalformedURLException;
import java.io.File;
import java.net.URL;
import java.net.URI;
import java.util.Arrays;
import java.util.Enumeration;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.net.NetworkInterface;
import java.util.function.Function;
import java.net.InetAddress;
import org.apache.logging.log4j.Logger;

public final class NetUtils
{
    private static final Logger LOGGER;
    private static final String UNKNOWN_LOCALHOST = "UNKNOWN_LOCALHOST";
    
    private NetUtils() {
    }
    
    public static String getLocalHostname() {
        return getHostname(InetAddress::getHostName);
    }
    
    public static String getCanonicalLocalHostname() {
        return getHostname(InetAddress::getCanonicalHostName);
    }
    
    private static String getHostname(final Function<? super InetAddress, ? extends String> callback) {
        try {
            final InetAddress address = InetAddress.getLocalHost();
            return (address == null) ? "UNKNOWN_LOCALHOST" : callback.apply(address);
        }
        catch (final UnknownHostException uhe) {
            try {
                final Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                while (interfaces.hasMoreElements()) {
                    final NetworkInterface nic = interfaces.nextElement();
                    final Enumeration<InetAddress> addresses = nic.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        final InetAddress address2 = addresses.nextElement();
                        if (!address2.isLoopbackAddress()) {
                            final String hostname = (String)callback.apply(address2);
                            if (hostname != null) {
                                return hostname;
                            }
                            continue;
                        }
                    }
                }
            }
            catch (final SocketException ex) {}
            NetUtils.LOGGER.error("Could not determine local host name", uhe);
            return "UNKNOWN_LOCALHOST";
        }
    }
    
    public static byte[] getMacAddress() {
        byte[] mac = null;
        try {
            final InetAddress localHost = InetAddress.getLocalHost();
            try {
                final NetworkInterface localInterface = NetworkInterface.getByInetAddress(localHost);
                if (isUpAndNotLoopback(localInterface)) {
                    mac = localInterface.getHardwareAddress();
                }
                if (mac == null) {
                    final Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
                    if (networkInterfaces != null) {
                        while (networkInterfaces.hasMoreElements() && mac == null) {
                            final NetworkInterface nic = networkInterfaces.nextElement();
                            if (isUpAndNotLoopback(nic)) {
                                mac = nic.getHardwareAddress();
                            }
                        }
                    }
                }
            }
            catch (final SocketException e) {
                NetUtils.LOGGER.catching(e);
            }
            if (ArrayUtils.isEmpty(mac) && localHost != null) {
                final byte[] address = localHost.getAddress();
                mac = Arrays.copyOf(address, 6);
            }
        }
        catch (final UnknownHostException ex) {}
        return mac;
    }
    
    public static String getMacAddressString() {
        final byte[] macAddr = getMacAddress();
        if (!ArrayUtils.isEmpty(macAddr)) {
            final StringBuilder sb = new StringBuilder(String.format("%02x", macAddr[0]));
            for (int i = 1; i < macAddr.length; ++i) {
                sb.append(":").append(String.format("%02x", macAddr[i]));
            }
            return sb.toString();
        }
        return null;
    }
    
    private static boolean isUpAndNotLoopback(final NetworkInterface ni) throws SocketException {
        return ni != null && !ni.isLoopback() && ni.isUp();
    }
    
    @SuppressFBWarnings(value = { "PATH_TRAVERSAL_IN" }, justification = "Currently `path` comes from a configuration file.")
    public static URI toURI(final String path) {
        try {
            return new URI(path);
        }
        catch (final URISyntaxException e) {
            try {
                final URL url = new URL(path);
                return new URI(url.getProtocol(), url.getHost(), url.getPath(), null);
            }
            catch (final MalformedURLException | URISyntaxException nestedEx) {
                return new File(path).toURI();
            }
        }
    }
    
    public static List<URI> toURIs(final String path) {
        final String[] parts = path.split(",");
        String scheme = null;
        final List<URI> uris = new ArrayList<URI>(parts.length);
        for (final String part : parts) {
            final URI uri = toURI((scheme != null) ? (scheme + ":" + part.trim()) : part.trim());
            if (scheme == null && uri.getScheme() != null) {
                scheme = uri.getScheme();
            }
            uris.add(uri);
        }
        return uris;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
