// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

public final class NoOpTransportGate implements ITransportGate
{
    private static final NoOpTransportGate instance;
    
    public static NoOpTransportGate getInstance() {
        return NoOpTransportGate.instance;
    }
    
    private NoOpTransportGate() {
    }
    
    @Override
    public boolean isConnected() {
        return true;
    }
    
    static {
        instance = new NoOpTransportGate();
    }
}
