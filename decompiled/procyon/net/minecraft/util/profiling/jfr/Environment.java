// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr;

import net.minecraft.server.MinecraftServer;

public enum Environment
{
    CLIENT("client"), 
    SERVER("server");
    
    private final String description;
    
    private Environment(final String description) {
        this.description = description;
    }
    
    public static Environment from(final MinecraftServer server) {
        return server.isDedicatedServer() ? Environment.SERVER : Environment.CLIENT;
    }
    
    public String getDescription() {
        return this.description;
    }
}
