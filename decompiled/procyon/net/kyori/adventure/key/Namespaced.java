// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.key;

import org.jetbrains.annotations.NotNull;

public interface Namespaced
{
    @KeyPattern.Namespace
    @NotNull
    String namespace();
}
