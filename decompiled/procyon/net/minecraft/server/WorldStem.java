// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.world.level.storage.WorldData;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.packs.resources.CloseableResourceManager;

record WorldStem(CloseableResourceManager resourceManager, ReloadableServerResources dataPackResources, LayeredRegistryAccess<RegistryLayer> registries, WorldData worldData) implements AutoCloseable {
    @Override
    public void close() {
        this.resourceManager.close();
    }
}
