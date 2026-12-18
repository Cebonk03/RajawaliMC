/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.holder;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.holder.RegistryHolder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
record ReferenceRegistryHolderImpl<API, ENTRY>(TypedKey<API> key) implements RegistryHolder.Reference<API, ENTRY>
{
    private static transient /* synthetic */ String JQyefjsQBv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

