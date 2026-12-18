/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.classloader;

import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import net.kyori.adventure.util.Services;

class PaperClassLoaderStorageAccess {
    static final PaperClassLoaderStorage INSTANCE = Services.service(PaperClassLoaderStorage.class).orElseThrow();
    private static transient /* synthetic */ String hOumDNFqRe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    PaperClassLoaderStorageAccess() {
    }
}

