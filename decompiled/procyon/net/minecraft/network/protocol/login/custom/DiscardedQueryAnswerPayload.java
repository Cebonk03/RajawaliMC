// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login.custom;

import net.minecraft.network.FriendlyByteBuf;

record DiscardedQueryAnswerPayload() implements CustomQueryAnswerPayload {
    public static final DiscardedQueryAnswerPayload INSTANCE;
    
    @Override
    public void write(final FriendlyByteBuf buffer) {
    }
    
    static {
        INSTANCE = new DiscardedQueryAnswerPayload();
    }
}
