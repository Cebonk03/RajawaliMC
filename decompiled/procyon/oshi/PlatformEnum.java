// 
// Decompiled by Procyon v0.6.0
// 

package oshi;

public enum PlatformEnum
{
    MACOS("macOS"), 
    LINUX("Linux"), 
    WINDOWS("Windows"), 
    SOLARIS("Solaris"), 
    FREEBSD("FreeBSD"), 
    OPENBSD("OpenBSD"), 
    WINDOWSCE("Windows CE"), 
    AIX("AIX"), 
    ANDROID("Android"), 
    GNU("GNU"), 
    KFREEBSD("kFreeBSD"), 
    NETBSD("NetBSD"), 
    UNKNOWN("Unknown");
    
    private final String name;
    
    private PlatformEnum(final String name) {
        this.name = name;
    }
    
    public String getName() {
        return this.name;
    }
    
    public static String getName(final int osType) {
        return getValue(osType).getName();
    }
    
    public static PlatformEnum getValue(final int osType) {
        if (osType < 0 || osType >= PlatformEnum.UNKNOWN.ordinal()) {
            return PlatformEnum.UNKNOWN;
        }
        return values()[osType];
    }
}
