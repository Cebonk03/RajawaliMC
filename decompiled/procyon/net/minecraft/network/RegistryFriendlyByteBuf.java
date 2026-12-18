// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.function.Function;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;

public class RegistryFriendlyByteBuf extends FriendlyByteBuf
{
    private final RegistryAccess registryAccess;
    
    public RegistryFriendlyByteBuf(final ByteBuf source, final RegistryAccess registryAccess) {
        super(source);
        this.registryAccess = registryAccess;
    }
    
    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }
    
    public static Function<ByteBuf, RegistryFriendlyByteBuf> decorator(final RegistryAccess registry) {
        return (Function<ByteBuf, RegistryFriendlyByteBuf>)(byteBuf -> new RegistryFriendlyByteBuf(byteBuf, registry));
    }
}
