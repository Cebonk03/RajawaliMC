// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader;

import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import io.papermc.paper.plugin.configuration.PluginMeta;

public class PaperClassloaderBytecodeModifier implements ClassloaderBytecodeModifier
{
    @Override
    public byte[] modify(final PluginMeta configuration, final byte[] bytecode) {
        return ReflectionRemapper.processClass(bytecode);
    }
}
