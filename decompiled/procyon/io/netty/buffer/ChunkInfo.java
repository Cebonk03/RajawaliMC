// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.buffer;

interface ChunkInfo
{
    int capacity();
    
    boolean isDirect();
    
    long memoryAddress();
}
