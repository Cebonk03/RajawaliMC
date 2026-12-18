// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.terminal.impl;

import org.jline.terminal.Terminal;

public final class NativeSignalHandler implements Terminal.SignalHandler
{
    public static final NativeSignalHandler SIG_DFL;
    public static final NativeSignalHandler SIG_IGN;
    
    private NativeSignalHandler() {
    }
    
    @Override
    public void handle(final Terminal.Signal signal) {
        throw new UnsupportedOperationException();
    }
    
    static {
        SIG_DFL = new NativeSignalHandler();
        SIG_IGN = new NativeSignalHandler();
    }
}
