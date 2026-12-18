// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader;

import net.kyori.adventure.util.Services;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface ClassloaderBytecodeModifier
{
    default ClassloaderBytecodeModifier bytecodeModifier() {
        return Provider.INSTANCE;
    }
    
    byte[] modify(final PluginMeta p0, final byte[] p1);
    
    public static class Provider
    {
        private static final ClassloaderBytecodeModifier INSTANCE;
        
        static {
            INSTANCE = Services.service(ClassloaderBytecodeModifier.class).orElseThrow();
        }
    }
}
