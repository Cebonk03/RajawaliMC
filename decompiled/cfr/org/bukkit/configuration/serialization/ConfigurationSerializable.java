/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.configuration.serialization;

import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface ConfigurationSerializable {
    @NotNull
    @ApiStatus.OverrideOnly
    public Map<String, Object> serialize();
}

