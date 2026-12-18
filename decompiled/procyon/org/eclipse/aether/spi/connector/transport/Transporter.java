// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.transport;

import java.io.Closeable;

public interface Transporter extends Closeable
{
    public static final int ERROR_OTHER = 0;
    public static final int ERROR_NOT_FOUND = 1;
    
    int classify(final Throwable p0);
    
    void peek(final PeekTask p0) throws Exception;
    
    void get(final GetTask p0) throws Exception;
    
    void put(final PutTask p0) throws Exception;
    
    void close();
}
