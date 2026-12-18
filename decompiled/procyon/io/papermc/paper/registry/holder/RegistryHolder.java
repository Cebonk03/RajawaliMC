// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.holder;

import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public sealed interface RegistryHolder<API, ENTRY> permits Reference, Inlined
{
    @ApiStatus.NonExtendable
    public non-sealed interface Inlined<API, ENTRY> extends RegistryHolder<API, ENTRY>
    {
        ENTRY entry();
    }
    
    @ApiStatus.NonExtendable
    public non-sealed interface Reference<API, ENTRY> extends RegistryHolder<API, ENTRY>
    {
        TypedKey<API> key();
    }
}
