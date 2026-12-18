package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Rotations;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;

public class CraftArmorStand extends CraftLivingEntity implements ArmorStand {
   public CraftArmorStand(CraftServer server, net.minecraft.world.entity.decoration.ArmorStand entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.decoration.ArmorStand getHandle() {
      return (net.minecraft.world.entity.decoration.ArmorStand)super.entity;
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
      return fromNMS(this.getHandle().getBodyPose());
   }

   @Override
   public void setBodyPose(EulerAngle pose) {
      this.getHandle().setBodyPose(toNMS(pose));
   }

   @Override
   public EulerAngle getLeftArmPose() {
      return fromNMS(this.getHandle().getLeftArmPose());
   }

   @Override
   public void setLeftArmPose(EulerAngle pose) {
      this.getHandle().setLeftArmPose(toNMS(pose));
   }

   @Override
   public EulerAngle getRightArmPose() {
      return fromNMS(this.getHandle().getRightArmPose());
   }

   @Override
   public void setRightArmPose(EulerAngle pose) {
      this.getHandle().setRightArmPose(toNMS(pose));
   }

   @Override
   public EulerAngle getLeftLegPose() {
      return fromNMS(this.getHandle().getLeftLegPose());
   }

   @Override
   public void setLeftLegPose(EulerAngle pose) {
      this.getHandle().setLeftLegPose(toNMS(pose));
   }

   @Override
   public EulerAngle getRightLegPose() {
      return fromNMS(this.getHandle().getRightLegPose());
   }

   @Override
   public void setRightLegPose(EulerAngle pose) {
      this.getHandle().setRightLegPose(toNMS(pose));
   }

   @Override
   public EulerAngle getHeadPose() {
      return fromNMS(this.getHandle().getHeadPose());
   }

   @Override
   public void setHeadPose(EulerAngle pose) {
      this.getHandle().setHeadPose(toNMS(pose));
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

   public static EulerAngle fromNMS(Rotations old) {
      return new EulerAngle(Math.toRadians(old.x()), Math.toRadians(old.y()), Math.toRadians(old.z()));
   }

   public static Rotations toNMS(EulerAngle old) {
      return new Rotations((float)Math.toDegrees(old.getX()), (float)Math.toDegrees(old.getY()), (float)Math.toDegrees(old.getZ()));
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
   public void addEquipmentLock(EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
      net.minecraft.world.entity.decoration.ArmorStand var10000 = this.getHandle();
      var10000.disabledSlots = var10000.disabledSlots | 1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8);
   }

   @Override
   public void removeEquipmentLock(EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
      net.minecraft.world.entity.decoration.ArmorStand var10000 = this.getHandle();
      var10000.disabledSlots = var10000.disabledSlots & ~(1 << CraftEquipmentSlot.getNMS(equipmentSlot).getFilterBit(lockType.ordinal() * 8));
   }

   @Override
   public boolean hasEquipmentLock(EquipmentSlot equipmentSlot, ArmorStand.LockType lockType) {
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
   public ItemStack getItem(EquipmentSlot slot) {
      Preconditions.checkArgument(slot != null, "slot cannot be null");
      Preconditions.checkArgument(slot != EquipmentSlot.BODY, "Cannot get body item");
      return this.getEquipment().getItem(slot);
   }

   @Override
   public void setItem(EquipmentSlot slot, ItemStack item) {
      Preconditions.checkArgument(slot != null, "slot cannot be null");
      Preconditions.checkArgument(slot != EquipmentSlot.BODY, "Cannot set body item");
      this.getEquipment().setItem(slot, item);
   }

   @Override
   public Set<EquipmentSlot> getDisabledSlots() {
      Set<EquipmentSlot> disabled = new HashSet<>();

      for (EquipmentSlot slot : EquipmentSlot.values()) {
         if (this.isSlotDisabled(slot)) {
            disabled.add(slot);
         }
      }

      return disabled;
   }

   @Override
   public void setDisabledSlots(EquipmentSlot... slots) {
      int disabled = 0;

      for (EquipmentSlot slot : slots) {
         if (slot != EquipmentSlot.OFF_HAND) {
            net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
            disabled += (1 << nmsSlot.getFilterBit(0)) + (1 << nmsSlot.getFilterBit(8)) + (1 << nmsSlot.getFilterBit(16));
         }
      }

      this.getHandle().disabledSlots = disabled;
   }

   @Override
   public void addDisabledSlots(EquipmentSlot... slots) {
      Set<EquipmentSlot> disabled = this.getDisabledSlots();
      Collections.addAll(disabled, slots);
      this.setDisabledSlots(disabled.toArray(new EquipmentSlot[0]));
   }

   @Override
   public void removeDisabledSlots(EquipmentSlot... slots) {
      Set<EquipmentSlot> disabled = this.getDisabledSlots();

      for (EquipmentSlot slot : slots) {
         disabled.remove(slot);
      }

      this.setDisabledSlots(disabled.toArray(new EquipmentSlot[0]));
   }

   @Override
   public boolean isSlotDisabled(EquipmentSlot slot) {
      return this.getHandle().isDisabled(CraftEquipmentSlot.getNMS(slot));
   }

   @Override
   public io.papermc.paper.math.Rotations getBodyRotations() {
      return fromNMSRotations(this.getHandle().getBodyPose());
   }

   @Override
   public void setBodyRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setBodyPose(toNMSRotations(rotations));
   }

   @Override
   public io.papermc.paper.math.Rotations getLeftArmRotations() {
      return fromNMSRotations(this.getHandle().getLeftArmPose());
   }

   @Override
   public void setLeftArmRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setLeftArmPose(toNMSRotations(rotations));
   }

   @Override
   public io.papermc.paper.math.Rotations getRightArmRotations() {
      return fromNMSRotations(this.getHandle().getRightArmPose());
   }

   @Override
   public void setRightArmRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setRightArmPose(toNMSRotations(rotations));
   }

   @Override
   public io.papermc.paper.math.Rotations getLeftLegRotations() {
      return fromNMSRotations(this.getHandle().getLeftLegPose());
   }

   @Override
   public void setLeftLegRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setLeftLegPose(toNMSRotations(rotations));
   }

   @Override
   public io.papermc.paper.math.Rotations getRightLegRotations() {
      return fromNMSRotations(this.getHandle().getRightLegPose());
   }

   @Override
   public void setRightLegRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setRightLegPose(toNMSRotations(rotations));
   }

   @Override
   public io.papermc.paper.math.Rotations getHeadRotations() {
      return fromNMSRotations(this.getHandle().getHeadPose());
   }

   @Override
   public void setHeadRotations(io.papermc.paper.math.Rotations rotations) {
      this.getHandle().setHeadPose(toNMSRotations(rotations));
   }

   private static io.papermc.paper.math.Rotations fromNMSRotations(Rotations old) {
      return io.papermc.paper.math.Rotations.ofDegrees(old.x(), old.y(), old.z());
   }

   private static Rotations toNMSRotations(io.papermc.paper.math.Rotations old) {
      return new Rotations((float)old.x(), (float)old.y(), (float)old.z());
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
