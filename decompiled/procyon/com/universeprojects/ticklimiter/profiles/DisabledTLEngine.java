// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.ticklimiter.profiles;

import com.universeprojects.ticklimiter.AbstractTLEngine;

public final class DisabledTLEngine extends AbstractTLEngine
{
    public DisabledTLEngine() {
        super(19.1);
    }
    
    @Override
    public boolean doTick(final int tickCount, final int ticksToSkip) {
        return true;
    }
}
