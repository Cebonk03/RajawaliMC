/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.holder;

import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public sealed interface RegistryHolder<API, ENTRY> {

    @ApiStatus.NonExtendable
    public static interface Inlined<API, ENTRY>
    extends RegistryHolder<API, ENTRY> {
        public ENTRY entry();
    }

    @ApiStatus.NonExtendable
    public static interface Reference<API, ENTRY>
    extends RegistryHolder<API, ENTRY> {
        public TypedKey<API> key();
    }
}

