// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import java.util.function.Consumer;

@FunctionalInterface
public interface RepositorySource
{
    void loadPacks(final Consumer<Pack> p0);
}
