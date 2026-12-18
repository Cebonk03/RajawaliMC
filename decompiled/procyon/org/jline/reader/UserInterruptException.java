// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public class UserInterruptException extends RuntimeException
{
    private static final long serialVersionUID = 6172232572140736750L;
    private final String partialLine;
    
    public UserInterruptException(final String partialLine) {
        this.partialLine = partialLine;
    }
    
    public String getPartialLine() {
        return this.partialLine;
    }
}
