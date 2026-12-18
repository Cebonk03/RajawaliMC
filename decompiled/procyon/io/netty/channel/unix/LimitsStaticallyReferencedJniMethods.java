// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.unix;

final class LimitsStaticallyReferencedJniMethods
{
    private LimitsStaticallyReferencedJniMethods() {
    }
    
    static native long ssizeMax();
    
    static native int iovMax();
    
    static native int uioMaxIov();
    
    static native int sizeOfjlong();
    
    static native int udsSunPathSize();
}
