// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.io.Serializable;

public final class ApiVersion implements Comparable<ApiVersion>, Serializable
{
    public static final ApiVersion CURRENT;
    public static final ApiVersion FLATTENING;
    public static final ApiVersion FIELD_NAME_PARITY;
    public static final ApiVersion ABSTRACT_COW;
    public static final ApiVersion NONE;
    private static final Map<String, ApiVersion> versions;
    private final boolean none;
    private final int major;
    private final int minor;
    private final int patch;
    private static final long serialVersionUID = 0L;
    
    private ApiVersion() {
        this.none = true;
        this.major = Integer.MIN_VALUE;
        this.minor = Integer.MIN_VALUE;
        this.patch = Integer.MIN_VALUE;
    }
    
    private ApiVersion(final int major, final int minor, final int patch) {
        this.none = false;
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }
    
    public static ApiVersion getOrCreateVersion(String versionString) {
        if (versionString == null || versionString.trim().isEmpty() || versionString.equalsIgnoreCase("none")) {
            return ApiVersion.versions.computeIfAbsent("none", s -> new ApiVersion());
        }
        final ApiVersion version = ApiVersion.versions.get(versionString);
        if (version != null) {
            return version;
        }
        final String[] versionParts = versionString.split("\\.");
        if (versionParts.length != 2 && versionParts.length != 3) {
            throw new IllegalArgumentException(String.format("API version string should be of format \"major.minor.patch\" or \"major.minor\", where \"major\", \"minor\" and \"patch\" are numbers. For example \"1.18.2\" or \"1.13\", but got '%s' instead.", versionString));
        }
        final int major = parseNumber(versionParts[0]);
        final int minor = parseNumber(versionParts[1]);
        int patch;
        if (versionParts.length == 3) {
            patch = parseNumber(versionParts[2]);
        }
        else {
            patch = 0;
        }
        versionString = toVersionString(major, minor, patch);
        return ApiVersion.versions.computeIfAbsent(versionString, s -> new ApiVersion(major, minor, patch));
    }
    
    private static int parseNumber(final String number) {
        return Integer.parseInt(number);
    }
    
    private static String toVersionString(final int major, final int minor, final int patch) {
        return major + "." + minor + "." + patch;
    }
    
    @Override
    public int compareTo(@NotNull final ApiVersion other) {
        int result = Integer.compare(this.major, other.major);
        if (result == 0) {
            result = Integer.compare(this.minor, other.minor);
        }
        if (result == 0) {
            result = Integer.compare(this.patch, other.patch);
        }
        return result;
    }
    
    public String getVersionString() {
        if (this.none) {
            return "none";
        }
        return toVersionString(this.major, this.minor, this.patch);
    }
    
    public boolean isNewerThan(final ApiVersion apiVersion) {
        return this.compareTo(apiVersion) > 0;
    }
    
    public boolean isOlderThan(final ApiVersion apiVersion) {
        return this.compareTo(apiVersion) < 0;
    }
    
    public boolean isNewerThanOrSameAs(final ApiVersion apiVersion) {
        return this.compareTo(apiVersion) >= 0;
    }
    
    public boolean isOlderThanOrSameAs(final ApiVersion apiVersion) {
        return this.compareTo(apiVersion) <= 0;
    }
    
    @Override
    public String toString() {
        return this.getVersionString();
    }
    
    static {
        versions = new HashMap<String, ApiVersion>();
        CURRENT = getOrCreateVersion(Versioning.getCurrentApiVersion());
        FLATTENING = getOrCreateVersion("1.13");
        FIELD_NAME_PARITY = getOrCreateVersion("1.20.5");
        ABSTRACT_COW = getOrCreateVersion("1.21.5");
        NONE = getOrCreateVersion("none");
    }
}
