// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.jtracy;

public class DiscontinuousFrame
{
    static final DiscontinuousFrame UNAVAILABLE;
    private final long id;
    
    DiscontinuousFrame(final long id) {
        this.id = id;
    }
    
    public void start() {
        if (this != DiscontinuousFrame.UNAVAILABLE) {
            TracyBindings.markFrameStart(this.id);
        }
    }
    
    public void end() {
        if (this != DiscontinuousFrame.UNAVAILABLE) {
            TracyBindings.markFrameEnd(this.id);
        }
    }
    
    static {
        UNAVAILABLE = new DiscontinuousFrame(0L);
    }
}
