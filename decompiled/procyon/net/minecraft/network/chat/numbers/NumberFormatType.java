// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public interface NumberFormatType<T extends NumberFormat>
{
    MapCodec<T> mapCodec();
    
    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();
}
