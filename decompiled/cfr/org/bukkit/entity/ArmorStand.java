/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.math.Rotations;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ArmorStand
extends LivingEntity {
    @Deprecated(since="1.15.2")
    @NotNull
    public ItemStack getItemInHand();

    @Deprecated(since="1.15.2")
    public void setItemInHand(@Nullable ItemStack var1);

    @Deprecated(since="1.15.2")
    @NotNull
    public ItemStack getBoots();

    @Deprecated(since="1.15.2")
    public void setBoots(@Nullable ItemStack var1);

    @Deprecated(since="1.15.2")
    @NotNull
    public ItemStack getLeggings();

    @Deprecated(since="1.15.2")
    public void setLeggings(@Nullable ItemStack var1);

    @Deprecated(since="1.15.2")
    @NotNull
    public ItemStack getChestplate();

    @Deprecated(since="1.15.2")
    public void setChestplate(@Nullable ItemStack var1);

    @Deprecated(since="1.15.2")
    @NotNull
    public ItemStack getHelmet();

    @Deprecated(since="1.15.2")
    public void setHelmet(@Nullable ItemStack var1);

    @NotNull
    public EulerAngle getBodyPose();

    public void setBodyPose(@NotNull EulerAngle var1);

    @NotNull
    public EulerAngle getLeftArmPose();

    public void setLeftArmPose(@NotNull EulerAngle var1);

    @NotNull
    public EulerAngle getRightArmPose();

    public void setRightArmPose(@NotNull EulerAngle var1);

    @NotNull
    public EulerAngle getLeftLegPose();

    public void setLeftLegPose(@NotNull EulerAngle var1);

    @NotNull
    public EulerAngle getRightLegPose();

    public void setRightLegPose(@NotNull EulerAngle var1);

    @NotNull
    public EulerAngle getHeadPose();

    public void setHeadPose(@NotNull EulerAngle var1);

    public boolean hasBasePlate();

    public void setBasePlate(boolean var1);

    public boolean isVisible();

    public void setVisible(boolean var1);

    public boolean hasArms();

    public void setArms(boolean var1);

    public boolean isSmall();

    public void setSmall(boolean var1);

    public boolean isMarker();

    public void setMarker(boolean var1);

    public void addEquipmentLock(@NotNull EquipmentSlot var1, @NotNull LockType var2);

    public void removeEquipmentLock(@NotNull EquipmentSlot var1, @NotNull LockType var2);

    public boolean hasEquipmentLock(@NotNull EquipmentSlot var1, @NotNull LockType var2);

    public boolean canMove();

    public void setCanMove(boolean var1);

    @Override
    public @NotNull EntityEquipment getEquipment();

    public boolean canTick();

    public void setCanTick(boolean var1);

    @NotNull
    public ItemStack getItem(@NotNull EquipmentSlot var1);

    public void setItem(@NotNull EquipmentSlot var1, @Nullable ItemStack var2);

    @NotNull
    public Set<EquipmentSlot> getDisabledSlots();

    public void setDisabledSlots(EquipmentSlot ... var1);

    public void addDisabledSlots(EquipmentSlot ... var1);

    public void removeDisabledSlots(EquipmentSlot ... var1);

    public boolean isSlotDisabled(@NotNull EquipmentSlot var1);

    @NotNull
    public Rotations getBodyRotations();

    public void setBodyRotations(@NotNull Rotations var1);

    @NotNull
    public Rotations getLeftArmRotations();

    public void setLeftArmRotations(@NotNull Rotations var1);

    @NotNull
    public Rotations getRightArmRotations();

    public void setRightArmRotations(@NotNull Rotations var1);

    @NotNull
    public Rotations getLeftLegRotations();

    public void setLeftLegRotations(@NotNull Rotations var1);

    @NotNull
    public Rotations getRightLegRotations();

    public void setRightLegRotations(@NotNull Rotations var1);

    @NotNull
    public Rotations getHeadRotations();

    public void setHeadRotations(@NotNull Rotations var1);

    public static enum LockType {
        ADDING_OR_CHANGING,
        REMOVING_OR_CHANGING,
        ADDING;

    }
}

