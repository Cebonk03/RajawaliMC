/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import org.bukkit.NamespacedKey;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public interface UseCooldownComponent
extends ConfigurationSerializable {
    public float getCooldownSeconds();

    public void setCooldownSeconds(float var1);

    @Nullable
    public NamespacedKey getCooldownGroup();

    public void setCooldownGroup(@Nullable NamespacedKey var1);
}

