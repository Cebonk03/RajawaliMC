// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.converters;

import java.util.Comparator;

public abstract class DataConverter<T, R>
{
    public static final Comparator<DataConverter<?, ?>> LOWEST_VERSION_COMPARATOR;
    protected final int toVersion;
    protected final int versionStep;
    
    public DataConverter(final int toVersion) {
        this.toVersion = toVersion;
        this.versionStep = 0;
    }
    
    public DataConverter(final int toVersion, final int versionStep) {
        this.toVersion = toVersion;
        this.versionStep = versionStep;
    }
    
    public final int getToVersion() {
        return this.toVersion;
    }
    
    public final int getVersionStep() {
        return this.versionStep;
    }
    
    public final long getEncodedVersion() {
        return encodeVersions(this.toVersion, this.versionStep);
    }
    
    public abstract R convert(final T p0, final long p1, final long p2);
    
    public static long encodeVersions(final int version, final int step) {
        return (long)version << 32 | ((long)step & 0xFFFFFFFFL);
    }
    
    public static int getVersion(final long encoded) {
        return (int)(encoded >>> 32);
    }
    
    public static int getStep(final long encoded) {
        return (int)encoded;
    }
    
    public static String encodedToString(final long encoded) {
        return getVersion(encoded) + "." + getStep(encoded);
    }
    
    static {
        LOWEST_VERSION_COMPARATOR = ((x, y) -> Long.compare(x.getEncodedVersion(), y.getEncodedVersion()));
    }
}
