// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

class GameTestEvent
{
    public final Long expectedDelay;
    public final Runnable assertion;
    
    private GameTestEvent(final Long expectedDelay, final Runnable assertion) {
        this.expectedDelay = expectedDelay;
        this.assertion = assertion;
    }
    
    static GameTestEvent create(final Runnable assertion) {
        return new GameTestEvent(null, assertion);
    }
    
    static GameTestEvent create(final long expectedDelay, final Runnable assertion) {
        return new GameTestEvent(expectedDelay, assertion);
    }
}
