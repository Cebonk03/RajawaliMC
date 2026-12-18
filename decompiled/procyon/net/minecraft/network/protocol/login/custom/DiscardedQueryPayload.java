// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

record DiscardedQueryPayload(Identifier id) implements CustomQueryPayload {
    @Override
    public void write(final FriendlyByteBuf buffer) {
    }
}
