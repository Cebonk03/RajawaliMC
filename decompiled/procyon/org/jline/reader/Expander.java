// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public interface Expander
{
    String expandHistory(final History p0, final String p1);
    
    String expandVar(final String p0);
}
