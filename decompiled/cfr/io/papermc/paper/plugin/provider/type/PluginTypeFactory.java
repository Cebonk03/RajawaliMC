/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.type;

import io.papermc.paper.plugin.configuration.PluginMeta;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public interface PluginTypeFactory<T, C extends PluginMeta> {
    public T build(JarFile var1, C var2, Path var3) throws Exception;

    public C create(JarFile var1, JarEntry var2) throws Exception;
}

