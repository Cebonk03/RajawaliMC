/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.classloader.ClassloaderBytecodeModifier;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;

public class PaperClassloaderBytecodeModifier
implements ClassloaderBytecodeModifier {
    private static transient /* synthetic */ String oSYtzBGenV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public byte[] modify(PluginMeta configuration, byte[] bytecode) {
        return ReflectionRemapper.processClass(bytecode);
    }
}

