/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.util.Services;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface ClassloaderBytecodeModifier {
    public static ClassloaderBytecodeModifier bytecodeModifier() {
        return Provider.INSTANCE;
    }

    public byte[] modify(PluginMeta var1, byte[] var2);

    public static class Provider {
        private static final ClassloaderBytecodeModifier INSTANCE = Services.service(ClassloaderBytecodeModifier.class).orElseThrow();
        private static transient /* synthetic */ String akxDoyVbeE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

