// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

public interface TransferListener
{
    void transferInitiated(final TransferEvent p0) throws TransferCancelledException;
    
    void transferStarted(final TransferEvent p0) throws TransferCancelledException;
    
    void transferProgressed(final TransferEvent p0) throws TransferCancelledException;
    
    void transferCorrupted(final TransferEvent p0) throws TransferCancelledException;
    
    void transferSucceeded(final TransferEvent p0);
    
    void transferFailed(final TransferEvent p0);
}
