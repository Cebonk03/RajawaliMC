// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

public abstract class AbstractTransferListener implements TransferListener
{
    protected AbstractTransferListener() {
    }
    
    @Override
    public void transferInitiated(final TransferEvent event) throws TransferCancelledException {
    }
    
    @Override
    public void transferStarted(final TransferEvent event) throws TransferCancelledException {
    }
    
    @Override
    public void transferProgressed(final TransferEvent event) throws TransferCancelledException {
    }
    
    @Override
    public void transferCorrupted(final TransferEvent event) throws TransferCancelledException {
    }
    
    @Override
    public void transferSucceeded(final TransferEvent event) {
    }
    
    @Override
    public void transferFailed(final TransferEvent event) {
    }
}
