// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.internal;

import java.nio.ByteBuffer;

interface Cleaner
{
    CleanableDirectBuffer allocate(final int p0);
    
    @Deprecated
    void freeDirectBuffer(final ByteBuffer p0);
}
