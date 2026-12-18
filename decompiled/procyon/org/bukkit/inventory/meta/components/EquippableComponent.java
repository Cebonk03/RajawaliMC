// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.bukkit.Tag;
import org.bukkit.entity.EntityType;
import java.util.Collection;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface EquippableComponent extends ConfigurationSerializable
{
    @NotNull
    EquipmentSlot getSlot();
    
    void setSlot(@NotNull final EquipmentSlot p0);
    
    @NotNull
    Sound getEquipSound();
    
    void setEquipSound(@Nullable final Sound p0);
    
    @Nullable
    NamespacedKey getModel();
    
    void setModel(@Nullable final NamespacedKey p0);
    
    @Nullable
    NamespacedKey getCameraOverlay();
    
    void setCameraOverlay(@Nullable final NamespacedKey p0);
    
    @Nullable
    Collection<EntityType> getAllowedEntities();
    
    void setAllowedEntities(@Nullable final EntityType p0);
    
    void setAllowedEntities(@Nullable final Collection<EntityType> p0);
    
    void setAllowedEntities(@Nullable final Tag<EntityType> p0);
    
    boolean isDispensable();
    
    void setDispensable(final boolean p0);
    
    boolean isSwappable();
    
    void setSwappable(final boolean p0);
    
    boolean isDamageOnHurt();
    
    void setDamageOnHurt(final boolean p0);
    
    boolean isEquipOnInteract();
    
    void setEquipOnInteract(final boolean p0);
}
