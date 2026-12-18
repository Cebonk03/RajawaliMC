// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

public interface CloseableResourceManager extends ResourceManager, AutoCloseable
{
    void close();
}
