package org.bukkit.craftbukkit;

import com.google.common.collect.BiMap;
import com.google.common.collect.EnumBiMap;
import java.util.Locale;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;

public final class CraftEquipmentSlot {
   private static final BiMap<EquipmentSlot, org.bukkit.inventory.EquipmentSlot> BRIDGE = Util.make(
      EnumBiMap.create(EquipmentSlot.class, org.bukkit.inventory.EquipmentSlot.class), data -> {
         data.put(EquipmentSlot.MAINHAND, org.bukkit.inventory.EquipmentSlot.HAND);
         data.put(EquipmentSlot.OFFHAND, org.bukkit.inventory.EquipmentSlot.OFF_HAND);
         data.put(EquipmentSlot.FEET, org.bukkit.inventory.EquipmentSlot.FEET);
         data.put(EquipmentSlot.LEGS, org.bukkit.inventory.EquipmentSlot.LEGS);
         data.put(EquipmentSlot.CHEST, org.bukkit.inventory.EquipmentSlot.CHEST);
         data.put(EquipmentSlot.HEAD, org.bukkit.inventory.EquipmentSlot.HEAD);
         data.put(EquipmentSlot.BODY, org.bukkit.inventory.EquipmentSlot.BODY);
         data.put(EquipmentSlot.SADDLE, org.bukkit.inventory.EquipmentSlot.SADDLE);
      }
   );

   private CraftEquipmentSlot() {
   }

   public static org.bukkit.inventory.EquipmentSlot getSlot(EquipmentSlot slot) {
      return BRIDGE.get(slot);
   }

   public static EquipmentSlotGroup getSlotGroup(net.minecraft.world.entity.EquipmentSlotGroup slotGroup) {
      return EquipmentSlotGroup.getByName(slotGroup.getSerializedName());
   }

   public static EquipmentSlot getNMS(org.bukkit.inventory.EquipmentSlot slot) {
      return BRIDGE.inverse().get(slot);
   }

   public static net.minecraft.world.entity.EquipmentSlotGroup getNMSGroup(EquipmentSlotGroup slot) {
      return net.minecraft.world.entity.EquipmentSlotGroup.valueOf(slot.toString().toUpperCase(Locale.ROOT));
   }

   public static org.bukkit.inventory.EquipmentSlot getHand(InteractionHand hand) {
      return hand == InteractionHand.MAIN_HAND ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND;
   }

   public static InteractionHand getHand(org.bukkit.inventory.EquipmentSlot hand) {
      if (hand == org.bukkit.inventory.EquipmentSlot.HAND) {
         return InteractionHand.MAIN_HAND;
      } else if (hand == org.bukkit.inventory.EquipmentSlot.OFF_HAND) {
         return InteractionHand.OFF_HAND;
      } else {
         throw new IllegalArgumentException("EquipmentSlot." + hand + " is not a hand");
      }
   }
}
