// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.util.Util;
import com.google.common.collect.EnumBiMap;
import net.minecraft.world.InteractionHand;
import java.util.Locale;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.BiMap;

public final class CraftEquipmentSlot
{
    private static final BiMap<EquipmentSlot, org.bukkit.inventory.EquipmentSlot> BRIDGE;
    
    private CraftEquipmentSlot() {
    }
    
    public static org.bukkit.inventory.EquipmentSlot getSlot(final EquipmentSlot slot) {
        return CraftEquipmentSlot.BRIDGE.get(slot);
    }
    
    public static org.bukkit.inventory.EquipmentSlotGroup getSlotGroup(final EquipmentSlotGroup slotGroup) {
        return org.bukkit.inventory.EquipmentSlotGroup.getByName(slotGroup.getSerializedName());
    }
    
    public static EquipmentSlot getNMS(final org.bukkit.inventory.EquipmentSlot slot) {
        return CraftEquipmentSlot.BRIDGE.inverse().get(slot);
    }
    
    public static EquipmentSlotGroup getNMSGroup(final org.bukkit.inventory.EquipmentSlotGroup slot) {
        return EquipmentSlotGroup.valueOf(slot.toString().toUpperCase(Locale.ROOT));
    }
    
    public static org.bukkit.inventory.EquipmentSlot getHand(final InteractionHand hand) {
        return (hand == InteractionHand.MAIN_HAND) ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND;
    }
    
    public static InteractionHand getHand(final org.bukkit.inventory.EquipmentSlot hand) {
        if (hand == org.bukkit.inventory.EquipmentSlot.HAND) {
            return InteractionHand.MAIN_HAND;
        }
        if (hand == org.bukkit.inventory.EquipmentSlot.OFF_HAND) {
            return InteractionHand.OFF_HAND;
        }
        throw new IllegalArgumentException("EquipmentSlot." + String.valueOf(hand) + " is not a hand");
    }
    
    static {
        BRIDGE = Util.make((BiMap<EquipmentSlot, org.bukkit.inventory.EquipmentSlot>)EnumBiMap.create((Class)EquipmentSlot.class, (Class)org.bukkit.inventory.EquipmentSlot.class), data -> {
            data.put((Object)EquipmentSlot.MAINHAND, (Object)org.bukkit.inventory.EquipmentSlot.HAND);
            data.put((Object)EquipmentSlot.OFFHAND, (Object)org.bukkit.inventory.EquipmentSlot.OFF_HAND);
            data.put((Object)EquipmentSlot.FEET, (Object)org.bukkit.inventory.EquipmentSlot.FEET);
            data.put((Object)EquipmentSlot.LEGS, (Object)org.bukkit.inventory.EquipmentSlot.LEGS);
            data.put((Object)EquipmentSlot.CHEST, (Object)org.bukkit.inventory.EquipmentSlot.CHEST);
            data.put((Object)EquipmentSlot.HEAD, (Object)org.bukkit.inventory.EquipmentSlot.HEAD);
            data.put((Object)EquipmentSlot.BODY, (Object)org.bukkit.inventory.EquipmentSlot.BODY);
            data.put((Object)EquipmentSlot.SADDLE, (Object)org.bukkit.inventory.EquipmentSlot.SADDLE);
        });
    }
}
