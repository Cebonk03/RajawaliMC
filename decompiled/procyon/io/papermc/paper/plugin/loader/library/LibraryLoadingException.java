// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library;

public class LibraryLoadingException extends RuntimeException
{
    public LibraryLoadingException(final String s) {
        super(s);
    }
    
    public LibraryLoadingException(final String s, final Exception e) {
        super(s, e);
    }
}
