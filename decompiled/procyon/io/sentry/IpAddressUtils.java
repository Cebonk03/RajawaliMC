// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Arrays;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class IpAddressUtils
{
    static final String DEFAULT_IP_ADDRESS = "{{auto}}";
    private static final List<String> DEFAULT_IP_ADDRESS_VALID_VALUES;
    
    private IpAddressUtils() {
    }
    
    public static boolean isDefault(@Nullable final String ipAddress) {
        return ipAddress != null && IpAddressUtils.DEFAULT_IP_ADDRESS_VALID_VALUES.contains(ipAddress);
    }
    
    static {
        DEFAULT_IP_ADDRESS_VALID_VALUES = Arrays.asList("{{auto}}", "{{ auto }}");
    }
}
