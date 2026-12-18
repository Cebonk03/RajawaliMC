// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

public interface IoRegistration
{
     <T> T attachment();
    
    long submit(final IoOps p0);
    
    boolean isValid();
    
    boolean cancel();
}
