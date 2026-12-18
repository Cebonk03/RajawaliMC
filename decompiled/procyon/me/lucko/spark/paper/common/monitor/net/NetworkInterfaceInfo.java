// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.net;

import org.jetbrains.annotations.VisibleForTesting;
import java.util.regex.Matcher;
import java.util.function.ToLongFunction;
import java.util.stream.IntStream;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import me.lucko.spark.paper.common.monitor.LinuxProc;
import java.util.Iterator;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class NetworkInterfaceInfo
{
    public static final NetworkInterfaceInfo ZERO;
    private final String name;
    private final long rxBytes;
    private final long rxPackets;
    private final long rxErrors;
    private final long txBytes;
    private final long txPackets;
    private final long txErrors;
    private static final Pattern PROC_NET_DEV_PATTERN;
    
    public NetworkInterfaceInfo(final String name, final long rxBytes, final long rxPackets, final long rxErrors, final long txBytes, final long txPackets, final long txErrors) {
        this.name = name;
        this.rxBytes = rxBytes;
        this.rxPackets = rxPackets;
        this.rxErrors = rxErrors;
        this.txBytes = txBytes;
        this.txPackets = txPackets;
        this.txErrors = txErrors;
    }
    
    public String getName() {
        return this.name;
    }
    
    public long getReceivedBytes() {
        return this.rxBytes;
    }
    
    public long getReceivedPackets() {
        return this.rxPackets;
    }
    
    public long getReceiveErrors() {
        return this.rxErrors;
    }
    
    public long getTransmittedBytes() {
        return this.txBytes;
    }
    
    public long getTransmittedPackets() {
        return this.txPackets;
    }
    
    public long getTransmitErrors() {
        return this.txErrors;
    }
    
    public long getBytes(final Direction direction) {
        switch (NetworkInterfaceInfo.NetworkInterfaceInfo$1.$SwitchMap$me$lucko$spark$common$monitor$net$Direction[direction.ordinal()]) {
            case 1: {
                return this.getReceivedBytes();
            }
            case 2: {
                return this.getTransmittedBytes();
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public long getPackets(final Direction direction) {
        switch (NetworkInterfaceInfo.NetworkInterfaceInfo$1.$SwitchMap$me$lucko$spark$common$monitor$net$Direction[direction.ordinal()]) {
            case 1: {
                return this.getReceivedPackets();
            }
            case 2: {
                return this.getTransmittedPackets();
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public boolean isZero() {
        return this.rxBytes == 0L && this.rxPackets == 0L && this.rxErrors == 0L && this.txBytes == 0L && this.txPackets == 0L && this.txErrors == 0L;
    }
    
    public NetworkInterfaceInfo subtract(final NetworkInterfaceInfo other) {
        if (other == NetworkInterfaceInfo.ZERO || other.isZero()) {
            return this;
        }
        return new NetworkInterfaceInfo(this.name, this.rxBytes - other.rxBytes, this.rxPackets - other.rxPackets, this.rxErrors - other.rxErrors, this.txBytes - other.txBytes, this.txPackets - other.txPackets, this.txErrors - other.txErrors);
    }
    
    public static Map<String, NetworkInterfaceInfo> difference(final Map<String, NetworkInterfaceInfo> current, final Map<String, NetworkInterfaceInfo> previous) {
        if (previous == null || previous.isEmpty()) {
            return current;
        }
        final ImmutableMap.Builder<String, NetworkInterfaceInfo> builder = ImmutableMap.builder();
        for (final NetworkInterfaceInfo netInf : current.values()) {
            final String name = netInf.getName();
            builder.put(name, netInf.subtract(previous.getOrDefault(name, NetworkInterfaceInfo.ZERO)));
        }
        return builder.build();
    }
    
    public static Map<String, NetworkInterfaceInfo> pollSystem() {
        try {
            final List<String> output = LinuxProc.NET_DEV.read();
            return read(output);
        }
        catch (final Exception e) {
            return Collections.emptyMap();
        }
    }
    
    @VisibleForTesting
    static Map<String, NetworkInterfaceInfo> read(final List<String> output) {
        if (output.size() < 3) {
            return Collections.emptyMap();
        }
        final String header = output.get(1);
        final String[] categories = header.split("\\|");
        if (categories.length != 3) {
            return Collections.emptyMap();
        }
        final List<String> rxFields = Arrays.asList(categories[1].trim().split("\\s+"));
        final List<String> txFields = Arrays.asList(categories[2].trim().split("\\s+"));
        final int rxFieldsLength = rxFields.size();
        final int txFieldsLength = txFields.size();
        final int fieldRxBytes = rxFields.indexOf("bytes");
        final int fieldRxPackets = rxFields.indexOf("packets");
        final int fieldRxErrors = rxFields.indexOf("errs");
        final int fieldTxBytes = rxFieldsLength + txFields.indexOf("bytes");
        final int fieldTxPackets = rxFieldsLength + txFields.indexOf("packets");
        final int fieldTxErrors = rxFieldsLength + txFields.indexOf("errs");
        final int expectedFields = rxFieldsLength + txFieldsLength;
        if (IntStream.of(fieldRxBytes, fieldRxPackets, fieldRxErrors, fieldTxBytes, fieldTxPackets, fieldTxErrors).anyMatch(i -> i == -1)) {
            return Collections.emptyMap();
        }
        final ImmutableMap.Builder<String, NetworkInterfaceInfo> builder = ImmutableMap.builder();
        for (final String line : output.subList(2, output.size())) {
            final Matcher matcher = NetworkInterfaceInfo.PROC_NET_DEV_PATTERN.matcher(line);
            if (matcher.matches()) {
                final String interfaceName = matcher.group(1);
                final String[] stringValues = matcher.group(2).trim().split("\\s+");
                if (stringValues.length != expectedFields) {
                    continue;
                }
                final long[] values = Arrays.stream(stringValues).mapToLong(Long::parseLong).toArray();
                builder.put(interfaceName, new NetworkInterfaceInfo(interfaceName, values[fieldRxBytes], values[fieldRxPackets], values[fieldRxErrors], values[fieldTxBytes], values[fieldTxPackets], values[fieldTxErrors]));
            }
        }
        return builder.build();
    }
    
    static {
        ZERO = new NetworkInterfaceInfo("", 0L, 0L, 0L, 0L, 0L, 0L);
        PROC_NET_DEV_PATTERN = Pattern.compile("^\\s*(\\w+):([\\d\\s]+)$");
    }
}
