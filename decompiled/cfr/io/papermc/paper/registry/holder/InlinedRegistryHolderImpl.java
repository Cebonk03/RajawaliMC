/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.holder;

import io.papermc.paper.registry.holder.RegistryHolder;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
record InlinedRegistryHolderImpl<API, ENTRY, M>(ENTRY entry, Holder.Direct<M> holder) implements RegistryHolder.Inlined<API, ENTRY>
{
    private static transient /* synthetic */ String mRuZsxETPs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

