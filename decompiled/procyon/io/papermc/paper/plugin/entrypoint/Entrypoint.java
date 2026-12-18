// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint;

import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;

public final class Entrypoint<T>
{
    public static final Entrypoint<PluginBootstrap> BOOTSTRAPPER;
    public static final Entrypoint<JavaPlugin> PLUGIN;
    private final String debugName;
    
    private Entrypoint(final String debugName) {
        this.debugName = debugName;
    }
    
    public String getDebugName() {
        return this.debugName;
    }
    
    static {
        BOOTSTRAPPER = new Entrypoint<PluginBootstrap>("bootstrapper");
        PLUGIN = new Entrypoint<JavaPlugin>("plugin");
    }
}
