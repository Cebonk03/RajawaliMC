// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.serialization;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

public interface ConfigurationSerializable
{
    @NotNull
    @ApiStatus.OverrideOnly
    Map<String, Object> serialize();
}
