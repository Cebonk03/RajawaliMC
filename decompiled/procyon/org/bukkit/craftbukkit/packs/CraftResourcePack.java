// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.packs;

import org.bukkit.craftbukkit.util.CraftChatMessage;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import org.bukkit.packs.ResourcePack;

public class CraftResourcePack implements ResourcePack
{
    private final MinecraftServer.ServerResourcePackInfo handle;
    
    public CraftResourcePack(final MinecraftServer.ServerResourcePackInfo handle) {
        this.handle = handle;
    }
    
    @Override
    public UUID getId() {
        return this.handle.id();
    }
    
    @Override
    public String getUrl() {
        return this.handle.url();
    }
    
    @Override
    public String getHash() {
        return this.handle.hash();
    }
    
    @Override
    public String getPrompt() {
        return (this.handle.prompt() == null) ? "" : CraftChatMessage.fromComponent(this.handle.prompt());
    }
    
    @Override
    public boolean isRequired() {
        return this.handle.isRequired();
    }
    
    @Override
    public String toString() {
        return "CraftResourcePack{id=" + String.valueOf(this.getId()) + ",url=" + this.getUrl() + ",hash=" + this.getHash() + ",prompt=" + this.getPrompt() + ",required=" + this.isRequired();
    }
}
