// 
// Decompiled by Procyon v0.6.0
// 

package oshi.jna.platform.unix;

import oshi.util.Util;
import com.sun.jna.Structure;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.Library;
import com.sun.jna.platform.unix.LibCAPI;

public interface CLibrary extends LibCAPI, Library
{
    public static final int AI_CANONNAME = 2;
    public static final int UT_LINESIZE = 32;
    public static final int UT_NAMESIZE = 32;
    public static final int UT_HOSTSIZE = 256;
    public static final int LOGIN_PROCESS = 6;
    public static final int USER_PROCESS = 7;
    
    int getpid();
    
    int getaddrinfo(final String p0, final String p1, final Addrinfo p2, final PointerByReference p3);
    
    void freeaddrinfo(final Pointer p0);
    
    String gai_strerror(final int p0);
    
    void setutxent();
    
    void endutxent();
    
    int sysctl(final int[] p0, final int p1, final Pointer p2, final LibCAPI.size_t.ByReference p3, final Pointer p4, final LibCAPI.size_t p5);
    
    int sysctlbyname(final String p0, final Pointer p1, final LibCAPI.size_t.ByReference p2, final Pointer p3, final LibCAPI.size_t p4);
    
    int sysctlnametomib(final String p0, final Pointer p1, final LibCAPI.size_t.ByReference p2);
    
    int open(final String p0, final int p1);
    
    LibCAPI.ssize_t pread(final int p0, final Pointer p1, final LibCAPI.size_t p2, final NativeLong p3);
    
    @Structure.FieldOrder({ "ai_flags", "ai_family", "ai_socktype", "ai_protocol", "ai_addrlen", "ai_addr", "ai_canonname", "ai_next" })
    public static class Addrinfo extends Structure implements AutoCloseable
    {
        public int ai_flags;
        public int ai_family;
        public int ai_socktype;
        public int ai_protocol;
        public int ai_addrlen;
        public CLibrary.Sockaddr.ByReference ai_addr;
        public String ai_canonname;
        public Addrinfo.ByReference ai_next;
        
        public Addrinfo() {
        }
        
        public Addrinfo(final Pointer p) {
            super(p);
            this.read();
        }
        
        public void close() {
            Util.freeMemory(this.getPointer());
        }
    }
}
