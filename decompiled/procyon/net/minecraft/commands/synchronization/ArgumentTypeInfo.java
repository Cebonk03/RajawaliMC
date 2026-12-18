// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization;

import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.ArgumentType;

public interface ArgumentTypeInfo<A extends ArgumentType<?>, T extends Template<A>>
{
    void serializeToNetwork(final T p0, final FriendlyByteBuf p1);
    
    T deserializeFromNetwork(final FriendlyByteBuf p0);
    
    void serializeToJson(final T p0, final JsonObject p1);
    
    T unpack(final A p0);
    
    public interface Template<A extends ArgumentType<?>>
    {
        A instantiate(final CommandBuildContext p0);
        
        ArgumentTypeInfo<A, ?> type();
    }
}
