// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import net.minecraft.core.Rotations;
import org.bukkit.util.EulerAngle;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ArmorStand;

public class CraftArmorStand extends CraftLivingEntity implements ArmorStand
{
    public CraftArmorStand(final CraftServer server, final net.minecraft.world.entity.decoration.ArmorStand entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.decoration.ArmorStand getHandle() {
        return (net.minecraft.world.entity.decoration.ArmorStand)super.entity;
    }
    
    @Override
    public ItemStack getItemInHand() {
        return this.getEquipment().getItemInMainHand();
    }
    
    @Override
    public void setItemInHand(final ItemStack item) {
        this.getEquipment().setItemInMainHand(item);
    }
    
    @Override
    public ItemStack getBoots() {
        return this.getEquipment().getBoots();
    }
    
    @Override
    public void setBoots(final ItemStack item) {
        this.getEquipment().setBoots(item);
    }
    
    @Override
    public ItemStack getLeggings() {
        return this.getEquipment().getLeggings();
    }
    
    @Override
    public void setLeggings(final ItemStack item) {
        this.getEquipment().setLeggings(item);
    }
    
    @Override
    public ItemStack getChestplate() {
        return this.getEquipment().getChestplate();
    }
    
    @Override
    public void setChestplate(final ItemStack item) {
        this.getEquipment().setChestplate(item);
    }
    
    @Override
    public ItemStack getHelmet() {
        return this.getEquipment().getHelmet();
    }
    
    @Override
    public void setHelmet(final ItemStack item) {
        this.getEquipment().setHelmet(item);
    }
    
    @Override
    public EulerAngle getBodyPose() {
        return fromNMS(this.getHandle().getBodyPose());
    }
    
    @Override
    public void setBodyPose(final EulerAngle pose) {
        this.getHandle().setBodyPose(toNMS(pose));
    }
    
    @Override
    public EulerAngle getLeftArmPose() {
        return fromNMS(this.getHandle().getLeftArmPose());
    }
    
    @Override
    public void setLeftArmPose(final EulerAngle pose) {
        this.getHandle().setLeftArmPose(toNMS(pose));
    }
    
    @Override
    public EulerAngle getRightArmPose() {
        return fromNMS(this.getHandle().getRightArmPose());
    }
    
    @Override
    public void setRightArmPose(final EulerAngle pose) {
        this.getHandle().setRightArmPose(toNMS(pose));
    }
    
    @Override
    public EulerAngle getLeftLegPose() {
        return fromNMS(this.getHandle().getLeftLegPose());
    }
    
    @Override
    public void setLeftLegPose(final EulerAngle pose) {
        this.getHandle().setLeftLegPose(toNMS(pose));
    }
    
    @Override
    public EulerAngle getRightLegPose() {
        return fromNMS(this.getHandle().getRightLegPose());
    }
    
    @Override
    public void setRightLegPose(final EulerAngle pose) {
        this.getHandle().setRightLegPose(toNMS(pose));
    }
    
    @Override
    public EulerAngle getHeadPose() {
        return fromNMS(this.getHandle().getHeadPose());
    }
    
    @Override
    public void setHeadPose(final EulerAngle pose) {
        this.getHandle().setHeadPose(toNMS(pose));
    }
    
    @Override
    public boolean hasBasePlate() {
        return this.getHandle().showBasePlate();
    }
    
    @Override
    public void setBasePlate(final boolean basePlate) {
        this.getHandle().setNoBasePlate(!basePlate);
    }
    
    @Override
    public void setGravity(final boolean gravity) {
        super.setGravity(gravity);
        this.getHandle().noPhysics = !gravity;
    }
    
    @Override
    public void setInvisible(final boolean invisible) {
        this.getHandle().setInvisible(invisible);
        super.setInvisible(invisible);
    }
    
    @Override
    public boolean isVisible() {
        return !this.getHandle().isInvisible();
    }
    
    @Override
    public void setVisible(final boolean visible) {
        this.getHandle().setInvisible(!visible);
    }
    
    @Override
    public boolean hasArms() {
        return this.getHandle().showArms();
    }
    
    @Override
    public void setArms(final boolean arms) {
        this.getHandle().setShowArms(arms);
    }
    
    @Override
    public boolean isSmall() {
        return this.getHandle().isSmall();
    }
    
    @Override
    public void setSmall(final boolean small) {
        this.getHandle().setSmall(small);
    }
    
    public static EulerAngle fromNMS(final Rotations old) {
        return new EulerAngle(Math.toRadians(old.x()), Math.toRadians(old.y()), Math.toRadians(old.z()));
    }
    
    public static Rotations toNMS(final EulerAngle old) {
        return new Rotations((float)Math.toDegrees(old.getX()), (float)Math.toDegrees(old.getY()), (float)Math.toDegrees(old.getZ()));
    }
    
    @Override
    public boolean isMarker() {
        return this.getHandle().isMarker();
    }
    
    @Override
    public void setMarker(final boolean marker) {
        this.getHandle().setMarker(marker);
    }
    
    @Override
    public void addEquipmentLock(final EquipmentSlot equipmentSlot, final LockType lockType) {
        final net.minecraft.world.entity.decoration.ArmorStand handle = this.getHandle();
        handle.disabledSlots |= 1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8);
    }
    
    @Override
    public void removeEquipmentLock(final EquipmentSlot equipmentSlot, final LockType lockType) {
        final net.minecraft.world.entity.decoration.ArmorStand handle = this.getHandle();
        handle.disabledSlots &= ~(1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8));
    }
    
    @Override
    public boolean hasEquipmentLock(final EquipmentSlot equipmentSlot, final LockType lockType) {
        return (this.getHandle().disabledSlots & 1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8)) != 0x0;
    }
    
    @Override
    public boolean canMove() {
        return this.getHandle().canMove;
    }
    
    @Override
    public void setCanMove(final boolean move) {
        this.getHandle().canMove = move;
    }
    
    @Override
    public ItemStack getItem(final EquipmentSlot slot) {
        Preconditions.checkArgument(slot != null, (Object)"slot cannot be null");
        Preconditions.checkArgument(slot != EquipmentSlot.BODY, (Object)"Cannot get body item");
        return this.getEquipment().getItem(slot);
    }
    
    @Override
    public void setItem(final EquipmentSlot slot, final ItemStack item) {
        Preconditions.checkArgument(slot != null, (Object)"slot cannot be null");
        Preconditions.checkArgument(slot != EquipmentSlot.BODY, (Object)"Cannot set body item");
        this.getEquipment().setItem(slot, item);
    }
    
    @Override
    public Set<EquipmentSlot> getDisabledSlots() {
        final Set<EquipmentSlot> disabled = new HashSet<EquipmentSlot>();
        for (final EquipmentSlot slot : EquipmentSlot.values()) {
            if (this.isSlotDisabled(slot)) {
                disabled.add(slot);
            }
        }
        return disabled;
    }
    
    @Override
    public void setDisabledSlots(final EquipmentSlot... slots) {
        int disabled = 0;
        for (final EquipmentSlot slot : slots) {
            if (slot != EquipmentSlot.OFF_HAND) {
                final net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
                disabled += (1 << nmsSlot.getFilterBit(0)) + (1 << nmsSlot.getFilterBit(8)) + (1 << nmsSlot.getFilterBit(16));
            }
        }
        this.getHandle().disabledSlots = disabled;
    }
    
    @Override
    public void addDisabledSlots(final EquipmentSlot... slots) {
        final Set<EquipmentSlot> disabled = this.getDisabledSlots();
        Collections.addAll(disabled, slots);
        this.setDisabledSlots((EquipmentSlot[])disabled.toArray(new EquipmentSlot[0]));
    }
    
    @Override
    public void removeDisabledSlots(final EquipmentSlot... slots) {
        final Set<EquipmentSlot> disabled = this.getDisabledSlots();
        for (final EquipmentSlot slot : slots) {
            disabled.remove(slot);
        }
        this.setDisabledSlots((EquipmentSlot[])disabled.toArray(new EquipmentSlot[0]));
    }
    
    @Override
    public boolean isSlotDisabled(final EquipmentSlot slot) {
        return this.getHandle().isDisabled(CraftEquipmentSlot.getNMS(slot));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getBodyRotations() {
        return fromNMSRotations(this.getHandle().getBodyPose());
    }
    
    @Override
    public void setBodyRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setBodyPose(toNMSRotations(rotations));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getLeftArmRotations() {
        return fromNMSRotations(this.getHandle().getLeftArmPose());
    }
    
    @Override
    public void setLeftArmRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setLeftArmPose(toNMSRotations(rotations));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getRightArmRotations() {
        return fromNMSRotations(this.getHandle().getRightArmPose());
    }
    
    @Override
    public void setRightArmRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setRightArmPose(toNMSRotations(rotations));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getLeftLegRotations() {
        return fromNMSRotations(this.getHandle().getLeftLegPose());
    }
    
    @Override
    public void setLeftLegRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setLeftLegPose(toNMSRotations(rotations));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getRightLegRotations() {
        return fromNMSRotations(this.getHandle().getRightLegPose());
    }
    
    @Override
    public void setRightLegRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setRightLegPose(toNMSRotations(rotations));
    }
    
    @Override
    public io.papermc.paper.math.Rotations getHeadRotations() {
        return fromNMSRotations(this.getHandle().getHeadPose());
    }
    
    @Override
    public void setHeadRotations(final io.papermc.paper.math.Rotations rotations) {
        this.getHandle().setHeadPose(toNMSRotations(rotations));
    }
    
    private static io.papermc.paper.math.Rotations fromNMSRotations(final Rotations old) {
        return io.papermc.paper.math.Rotations.ofDegrees(old.x(), old.y(), old.z());
    }
    
    private static Rotations toNMSRotations(final io.papermc.paper.math.Rotations old) {
        return new Rotations((float)old.x(), (float)old.y(), (float)old.z());
    }
    
    @Override
    public boolean canTick() {
        return this.getHandle().canTick;
    }
    
    @Override
    public void setCanTick(final boolean tick) {
        this.getHandle().canTick = tick;
        this.getHandle().canTickSetByAPI = true;
    }
}
