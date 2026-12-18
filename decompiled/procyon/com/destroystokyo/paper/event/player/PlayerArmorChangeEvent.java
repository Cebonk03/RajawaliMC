// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.bukkit.Material;
import java.util.Set;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
@ApiStatus.Obsolete(since = "1.21.4")
public class PlayerArmorChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final SlotType slotType;
    private final ItemStack oldItem;
    private final ItemStack newItem;
    
    @ApiStatus.Internal
    public PlayerArmorChangeEvent(final Player player, final SlotType slotType, final ItemStack oldItem, final ItemStack newItem) {
        super(player);
        this.slotType = slotType;
        this.oldItem = oldItem;
        this.newItem = newItem;
    }
    
    @Deprecated(since = "1.21.4")
    public SlotType getSlotType() {
        return this.slotType;
    }
    
    public EquipmentSlot getSlot() {
        return switch (this.slotType.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            case 3 -> EquipmentSlot.FEET;
        };
    }
    
    public ItemStack getOldItem() {
        return this.oldItem;
    }
    
    public ItemStack getNewItem() {
        return this.newItem;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerArmorChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerArmorChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    @Deprecated(since = "1.21.4")
    public enum SlotType
    {
        HEAD(new Material[] { Material.COPPER_HELMET, Material.NETHERITE_HELMET, Material.DIAMOND_HELMET, Material.GOLDEN_HELMET, Material.IRON_HELMET, Material.CHAINMAIL_HELMET, Material.LEATHER_HELMET, Material.CARVED_PUMPKIN, Material.PLAYER_HEAD, Material.SKELETON_SKULL, Material.ZOMBIE_HEAD, Material.CREEPER_HEAD, Material.WITHER_SKELETON_SKULL, Material.TURTLE_HELMET, Material.DRAGON_HEAD, Material.PIGLIN_HEAD }), 
        CHEST(new Material[] { Material.COPPER_CHESTPLATE, Material.NETHERITE_CHESTPLATE, Material.DIAMOND_CHESTPLATE, Material.GOLDEN_CHESTPLATE, Material.IRON_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE, Material.LEATHER_CHESTPLATE, Material.ELYTRA }), 
        LEGS(new Material[] { Material.COPPER_LEGGINGS, Material.NETHERITE_LEGGINGS, Material.DIAMOND_LEGGINGS, Material.GOLDEN_LEGGINGS, Material.IRON_LEGGINGS, Material.CHAINMAIL_LEGGINGS, Material.LEATHER_LEGGINGS }), 
        FEET(new Material[] { Material.COPPER_BOOTS, Material.NETHERITE_BOOTS, Material.DIAMOND_BOOTS, Material.GOLDEN_BOOTS, Material.IRON_BOOTS, Material.CHAINMAIL_BOOTS, Material.LEATHER_BOOTS });
        
        private final Set<Material> types;
        
        private SlotType(final Material[] types) {
            this.types = Set.of(types);
        }
        
        public Set<Material> getTypes() {
            return this.types;
        }
        
        public static SlotType getByMaterial(final Material material) {
            for (final SlotType slotType : values()) {
                if (slotType.getTypes().contains(material)) {
                    return slotType;
                }
            }
            return null;
        }
        
        public static boolean isEquipable(final Material material) {
            return getByMaterial(material) != null;
        }
    }
}
