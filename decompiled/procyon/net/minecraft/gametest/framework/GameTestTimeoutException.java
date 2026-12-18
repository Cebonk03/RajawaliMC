// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

public class GameTestTimeoutException extends GameTestException
{
    protected final Component message;
    
    public GameTestTimeoutException(final Component message) {
        super(message.getString());
        this.message = message;
    }
    
    @Override
    public Component getDescription() {
        return this.message;
    }
}
