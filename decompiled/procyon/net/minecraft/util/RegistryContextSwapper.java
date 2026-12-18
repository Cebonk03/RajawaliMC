// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.serialization.DataResult;
import net.minecraft.core.HolderLookup;
import com.mojang.serialization.Codec;

public interface RegistryContextSwapper
{
     <T> DataResult<T> swapTo(final Codec<T> p0, final T p1, final HolderLookup.Provider p2);
}
