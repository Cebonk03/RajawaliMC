// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import io.papermc.paper.math.Rotations;
import java.util.Set;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.EulerAngle;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface ArmorStand extends LivingEntity
{
    @Deprecated(since = "1.15.2")
    @NotNull
    ItemStack getItemInHand();
    
    @Deprecated(since = "1.15.2")
    void setItemInHand(@Nullable final ItemStack p0);
    
    @Deprecated(since = "1.15.2")
    @NotNull
    ItemStack getBoots();
    
    @Deprecated(since = "1.15.2")
    void setBoots(@Nullable final ItemStack p0);
    
    @Deprecated(since = "1.15.2")
    @NotNull
    ItemStack getLeggings();
    
    @Deprecated(since = "1.15.2")
    void setLeggings(@Nullable final ItemStack p0);
    
    @Deprecated(since = "1.15.2")
    @NotNull
    ItemStack getChestplate();
    
    @Deprecated(since = "1.15.2")
    void setChestplate(@Nullable final ItemStack p0);
    
    @Deprecated(since = "1.15.2")
    @NotNull
    ItemStack getHelmet();
    
    @Deprecated(since = "1.15.2")
    void setHelmet(@Nullable final ItemStack p0);
    
    @NotNull
    EulerAngle getBodyPose();
    
    void setBodyPose(@NotNull final EulerAngle p0);
    
    @NotNull
    EulerAngle getLeftArmPose();
    
    void setLeftArmPose(@NotNull final EulerAngle p0);
    
    @NotNull
    EulerAngle getRightArmPose();
    
    void setRightArmPose(@NotNull final EulerAngle p0);
    
    @NotNull
    EulerAngle getLeftLegPose();
    
    void setLeftLegPose(@NotNull final EulerAngle p0);
    
    @NotNull
    EulerAngle getRightLegPose();
    
    void setRightLegPose(@NotNull final EulerAngle p0);
    
    @NotNull
    EulerAngle getHeadPose();
    
    void setHeadPose(@NotNull final EulerAngle p0);
    
    boolean hasBasePlate();
    
    void setBasePlate(final boolean p0);
    
    boolean isVisible();
    
    void setVisible(final boolean p0);
    
    boolean hasArms();
    
    void setArms(final boolean p0);
    
    boolean isSmall();
    
    void setSmall(final boolean p0);
    
    boolean isMarker();
    
    void setMarker(final boolean p0);
    
    void addEquipmentLock(@NotNull final EquipmentSlot p0, @NotNull final LockType p1);
    
    void removeEquipmentLock(@NotNull final EquipmentSlot p0, @NotNull final LockType p1);
    
    boolean hasEquipmentLock(@NotNull final EquipmentSlot p0, @NotNull final LockType p1);
    
    boolean canMove();
    
    void setCanMove(final boolean p0);
    
    EntityEquipment getEquipment();
    
    boolean canTick();
    
    void setCanTick(final boolean p0);
    
    @NotNull
    ItemStack getItem(@NotNull final EquipmentSlot p0);
    
    void setItem(@NotNull final EquipmentSlot p0, @Nullable final ItemStack p1);
    
    @NotNull
    Set<EquipmentSlot> getDisabledSlots();
    
    void setDisabledSlots(@NotNull final EquipmentSlot... p0);
    
    void addDisabledSlots(@NotNull final EquipmentSlot... p0);
    
    void removeDisabledSlots(@NotNull final EquipmentSlot... p0);
    
    boolean isSlotDisabled(@NotNull final EquipmentSlot p0);
    
    @NotNull
    Rotations getBodyRotations();
    
    void setBodyRotations(@NotNull final Rotations p0);
    
    @NotNull
    Rotations getLeftArmRotations();
    
    void setLeftArmRotations(@NotNull final Rotations p0);
    
    @NotNull
    Rotations getRightArmRotations();
    
    void setRightArmRotations(@NotNull final Rotations p0);
    
    @NotNull
    Rotations getLeftLegRotations();
    
    void setLeftLegRotations(@NotNull final Rotations p0);
    
    @NotNull
    Rotations getRightLegRotations();
    
    void setRightLegRotations(@NotNull final Rotations p0);
    
    @NotNull
    Rotations getHeadRotations();
    
    void setHeadRotations(@NotNull final Rotations p0);
    
    public enum LockType
    {
        ADDING_OR_CHANGING, 
        REMOVING_OR_CHANGING, 
        ADDING;
    }
}
