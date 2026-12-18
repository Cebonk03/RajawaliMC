// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public class SyntaxError extends RuntimeException
{
    private static final long serialVersionUID = 1L;
    private final int line;
    private final int column;
    
    public SyntaxError(final int line, final int column, final String message) {
        super(message);
        this.line = line;
        this.column = column;
    }
    
    public int column() {
        return this.column;
    }
    
    public int line() {
        return this.line;
    }
}
