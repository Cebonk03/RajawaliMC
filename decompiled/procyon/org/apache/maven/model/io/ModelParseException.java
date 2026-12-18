// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.io;

import java.io.IOException;

public class ModelParseException extends IOException
{
    private final int lineNumber;
    private final int columnNumber;
    
    public ModelParseException(final String message, final int lineNumber, final int columnNumber) {
        super(message);
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
    }
    
    public ModelParseException(final String message, final int lineNumber, final int columnNumber, final Throwable cause) {
        super(message);
        this.initCause(cause);
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
    }
    
    public int getLineNumber() {
        return this.lineNumber;
    }
    
    public int getColumnNumber() {
        return this.columnNumber;
    }
}
