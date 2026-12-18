package io.papermc.paper.plugin.provider.classloader;

import net.kyori.adventure.util.Services;

class PaperClassLoaderStorageAccess {
   static final PaperClassLoaderStorage INSTANCE = Services.service(PaperClassLoaderStorage.class).orElseThrow();
}
