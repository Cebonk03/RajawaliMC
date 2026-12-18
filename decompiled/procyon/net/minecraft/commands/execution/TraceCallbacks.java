// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import net.minecraft.resources.Identifier;

public interface TraceCallbacks extends AutoCloseable
{
    void onCommand(final int p0, final String p1);
    
    void onReturn(final int p0, final String p1, final int p2);
    
    void onError(final String p0);
    
    void onCall(final int p0, final Identifier p1, final int p2);
    
    void close();
}
