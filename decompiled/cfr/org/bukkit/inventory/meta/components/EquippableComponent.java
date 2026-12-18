/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import java.util.Collection;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public interface EquippableComponent
extends ConfigurationSerializable {
    @NotNull
    public EquipmentSlot getSlot();

    public void setSlot(@NotNull EquipmentSlot var1);

    @NotNull
    public Sound getEquipSound();

    public void setEquipSound(@Nullable Sound var1);

    @Nullable
    public NamespacedKey getModel();

    public void setModel(@Nullable NamespacedKey var1);

    @Nullable
    public NamespacedKey getCameraOverlay();

    public void setCameraOverlay(@Nullable NamespacedKey var1);

    @Nullable
    public Collection<EntityType> getAllowedEntities();

    public void setAllowedEntities(@Nullable EntityType var1);

    public void setAllowedEntities(@Nullable Collection<EntityType> var1);

    public void setAllowedEntities(@Nullable Tag<EntityType> var1);

    public boolean isDispensable();

    public void setDispensable(boolean var1);

    public boolean isSwappable();

    public void setSwappable(boolean var1);

    public boolean isDamageOnHurt();

    public void setDamageOnHurt(boolean var1);

    public boolean isEquipOnInteract();

    public void setEquipOnInteract(boolean var1);
}

