// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public class EndOfFileException extends RuntimeException
{
    private static final long serialVersionUID = 528485360925144689L;
    private String partialLine;
    
    public EndOfFileException() {
    }
    
    public EndOfFileException(final String message) {
        super(message);
    }
    
    public EndOfFileException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    public EndOfFileException(final Throwable cause) {
        super(cause);
    }
    
    public EndOfFileException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
    public EndOfFileException partialLine(final String partialLine) {
        this.partialLine = partialLine;
        return this;
    }
    
    public String getPartialLine() {
        return this.partialLine;
    }
}
