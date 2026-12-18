// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.classloader;

import net.kyori.adventure.util.Services;

class PaperClassLoaderStorageAccess
{
    static final PaperClassLoaderStorage INSTANCE;
    
    static {
        INSTANCE = Services.service(PaperClassLoaderStorage.class).orElseThrow();
    }
}
