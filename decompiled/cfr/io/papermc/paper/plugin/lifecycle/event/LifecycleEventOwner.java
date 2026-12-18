/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface LifecycleEventOwner {
    public PluginMeta getPluginMeta();
}

