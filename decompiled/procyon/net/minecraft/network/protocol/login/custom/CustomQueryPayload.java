// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public interface CustomQueryPayload
{
    Identifier id();
    
    void write(final FriendlyByteBuf p0);
}
