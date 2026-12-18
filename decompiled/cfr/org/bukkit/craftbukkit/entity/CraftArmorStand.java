/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.math.Rotations;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;

public class CraftArmorStand
extends CraftLivingEntity
implements org.bukkit.entity.ArmorStand {
    private static transient /* synthetic */ String VrWfVIBFwn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftArmorStand(CraftServer server, ArmorStand entity) {
        super(server, entity);
    }

    @Override
    public ArmorStand getHandle() {
        return (ArmorStand)this.entity;
    }

    @Override
    public ItemStack getItemInHand() {
        return this.getEquipment().getItemInMainHand();
    }

    @Override
    public void setItemInHand(ItemStack item) {
        this.getEquipment().setItemInMainHand(item);
    }

    @Override
    public ItemStack getBoots() {
        return this.getEquipment().getBoots();
    }

    @Override
    public void setBoots(ItemStack item) {
        this.getEquipment().setBoots(item);
    }

    @Override
    public ItemStack getLeggings() {
        return this.getEquipment().getLeggings();
    }

    @Override
    public void setLeggings(ItemStack item) {
        this.getEquipment().setLeggings(item);
    }

    @Override
    public ItemStack getChestplate() {
        return this.getEquipment().getChestplate();
    }

    @Override
    public void setChestplate(ItemStack item) {
        this.getEquipment().setChestplate(item);
    }

    @Override
    public ItemStack getHelmet() {
        return this.getEquipment().getHelmet();
    }

    @Override
    public void setHelmet(ItemStack item) {
        this.getEquipment().setHelmet(item);
    }

    @Override
    public EulerAngle getBodyPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getBodyPose());
    }

    @Override
    public void setBodyPose(EulerAngle pose) {
        this.getHandle().setBodyPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public EulerAngle getLeftArmPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getLeftArmPose());
    }

    @Override
    public void setLeftArmPose(EulerAngle pose) {
        this.getHandle().setLeftArmPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public EulerAngle getRightArmPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getRightArmPose());
    }

    @Override
    public void setRightArmPose(EulerAngle pose) {
        this.getHandle().setRightArmPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public EulerAngle getLeftLegPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getLeftLegPose());
    }

    @Override
    public void setLeftLegPose(EulerAngle pose) {
        this.getHandle().setLeftLegPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public EulerAngle getRightLegPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getRightLegPose());
    }

    @Override
    public void setRightLegPose(EulerAngle pose) {
        this.getHandle().setRightLegPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public EulerAngle getHeadPose() {
        return CraftArmorStand.fromNMS(this.getHandle().getHeadPose());
    }

    @Override
    public void setHeadPose(EulerAngle pose) {
        this.getHandle().setHeadPose(CraftArmorStand.toNMS(pose));
    }

    @Override
    public boolean hasBasePlate() {
        return this.getHandle().showBasePlate();
    }

    @Override
    public void setBasePlate(boolean basePlate) {
        this.getHandle().setNoBasePlate(!basePlate);
    }

    @Override
    public void setGravity(boolean gravity) {
        super.setGravity(gravity);
        this.getHandle().noPhysics = !gravity;
    }

    @Override
    public void setInvisible(boolean invisible) {
        this.getHandle().setInvisible(invisible);
        super.setInvisible(invisible);
    }

    @Override
    public boolean isVisible() {
        return !this.getHandle().isInvisible();
    }

    @Override
    public void setVisible(boolean visible) {
        this.getHandle().setInvisible(!visible);
    }

    @Override
    public boolean hasArms() {
        return this.getHandle().showArms();
    }

    @Override
    public void setArms(boolean arms) {
        this.getHandle().setShowArms(arms);
    }

    @Override
    public boolean isSmall() {
        return this.getHandle().isSmall();
    }

    @Override
    public void setSmall(boolean small) {
        this.getHandle().setSmall(small);
    }

    public static EulerAngle fromNMS(net.minecraft.core.Rotations old) {
        return new EulerAngle(Math.toRadians(old.x()), Math.toRadians(old.y()), Math.toRadians(old.z()));
    }

    public static net.minecraft.core.Rotations toNMS(EulerAngle old) {
        return new net.minecraft.core.Rotations((float)Math.toDegrees(old.getX()), (float)Math.toDegrees(old.getY()), (float)Math.toDegrees(old.getZ()));
    }

    @Override
    public boolean isMarker() {
        return this.getHandle().isMarker();
    }

    @Override
    public void setMarker(boolean marker) {
        this.getHandle().setMarker(marker);
    }

    @Override
    public void addEquipmentLock(org.bukkit.inventory.EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
        this.getHandle().disabledSlots |= 1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8);
    }

    @Override
    public void removeEquipmentLock(org.bukkit.inventory.EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
        this.getHandle().disabledSlots &= ~(1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8));
    }

    @Override
    public boolean hasEquipmentLock(org.bukkit.inventory.EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
        return (this.getHandle().disabledSlots & 1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8)) != 0;
    }

    @Override
    public boolean canMove() {
        return this.getHandle().canMove;
    }

    @Override
    public void setCanMove(boolean move) {
        this.getHandle().canMove = move;
    }

    @Override
    public ItemStack getItem(org.bukkit.inventory.EquipmentSlot slot) {
        Preconditions.checkArgument(slot != null, "slot cannot be null");
        Preconditions.checkArgument(slot != org.bukkit.inventory.EquipmentSlot.BODY, "Cannot get body item");
        return this.getEquipment().getItem(slot);
    }

    @Override
    public void setItem(org.bukkit.inventory.EquipmentSlot slot, ItemStack item) {
        Preconditions.checkArgument(slot != null, "slot cannot be null");
        Preconditions.checkArgument(slot != org.bukkit.inventory.EquipmentSlot.BODY, "Cannot set body item");
        this.getEquipment().setItem(slot, item);
    }

    @Override
    public Set<org.bukkit.inventory.EquipmentSlot> getDisabledSlots() {
        HashSet<org.bukkit.inventory.EquipmentSlot> disabled = new HashSet<org.bukkit.inventory.EquipmentSlot>();
        for (org.bukkit.inventory.EquipmentSlot slot : org.bukkit.inventory.EquipmentSlot.values()) {
            if (!this.isSlotDisabled(slot)) continue;
            disabled.add(slot);
        }
        return disabled;
    }

    @Override
    public void setDisabledSlots(org.bukkit.inventory.EquipmentSlot ... slots) {
        int disabled = 0;
        for (org.bukkit.inventory.EquipmentSlot slot : slots) {
            if (slot == org.bukkit.inventory.EquipmentSlot.OFF_HAND) continue;
            EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
            disabled += (1 << nmsSlot.getFilterBit(0)) + (1 << nmsSlot.getFilterBit(8)) + (1 << nmsSlot.getFilterBit(16));
        }
        this.getHandle().disabledSlots = disabled;
    }

    @Override
    public void addDisabledSlots(org.bukkit.inventory.EquipmentSlot ... slots) {
        Set<org.bukkit.inventory.EquipmentSlot> disabled = this.getDisabledSlots();
        Collections.addAll(disabled, slots);
        this.setDisabledSlots(disabled.toArray(new org.bukkit.inventory.EquipmentSlot[0]));
    }

    @Override
    public void removeDisabledSlots(org.bukkit.inventory.EquipmentSlot ... slots) {
        Set<org.bukkit.inventory.EquipmentSlot> disabled = this.getDisabledSlots();
        for (org.bukkit.inventory.EquipmentSlot slot : slots) {
            disabled.remove((Object)slot);
        }
        this.setDisabledSlots(disabled.toArray(new org.bukkit.inventory.EquipmentSlot[0]));
    }

    @Override
    public boolean isSlotDisabled(org.bukkit.inventory.EquipmentSlot slot) {
        return this.getHandle().isDisabled(CraftEquipmentSlot.getNMS(slot));
    }

    @Override
    public Rotations getBodyRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getBodyPose());
    }

    @Override
    public void setBodyRotations(Rotations rotations) {
        this.getHandle().setBodyPose(CraftArmorStand.toNMSRotations(rotations));
    }

    @Override
    public Rotations getLeftArmRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getLeftArmPose());
    }

    @Override
    public void setLeftArmRotations(Rotations rotations) {
        this.getHandle().setLeftArmPose(CraftArmorStand.toNMSRotations(rotations));
    }

    @Override
    public Rotations getRightArmRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getRightArmPose());
    }

    @Override
    public void setRightArmRotations(Rotations rotations) {
        this.getHandle().setRightArmPose(CraftArmorStand.toNMSRotations(rotations));
    }

    @Override
    public Rotations getLeftLegRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getLeftLegPose());
    }

    @Override
    public void setLeftLegRotations(Rotations rotations) {
        this.getHandle().setLeftLegPose(CraftArmorStand.toNMSRotations(rotations));
    }

    @Override
    public Rotations getRightLegRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getRightLegPose());
    }

    @Override
    public void setRightLegRotations(Rotations rotations) {
        this.getHandle().setRightLegPose(CraftArmorStand.toNMSRotations(rotations));
    }

    @Override
    public Rotations getHeadRotations() {
        return CraftArmorStand.fromNMSRotations(this.getHandle().getHeadPose());
    }

    @Override
    public void setHeadRotations(Rotations rotations) {
        this.getHandle().setHeadPose(CraftArmorStand.toNMSRotations(rotations));
    }

    private static Rotations fromNMSRotations(net.minecraft.core.Rotations old) {
        return Rotations.ofDegrees(old.x(), old.y(), old.z());
    }

    private static net.minecraft.core.Rotations toNMSRotations(Rotations old) {
        return new net.minecraft.core.Rotations((float)old.x(), (float)old.y(), (float)old.z());
    }

    @Override
    public boolean canTick() {
        return this.getHandle().canTick;
    }

    @Override
    public void setCanTick(boolean tick) {
        this.getHandle().canTick = tick;
        this.getHandle().canTickSetByAPI = true;
    }
}

