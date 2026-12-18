// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

public class UnknownGameTestException extends GameTestException
{
    private final Throwable reason;
    
    public UnknownGameTestException(final Throwable message) {
        super(message.getMessage());
        this.reason = message;
    }
    
    @Override
    public Component getDescription() {
        return Component.translatable("test.error.unknown", this.reason.getMessage());
    }
}
