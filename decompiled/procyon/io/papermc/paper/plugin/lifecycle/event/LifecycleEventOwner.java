// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface LifecycleEventOwner
{
    PluginMeta getPluginMeta();
}
