// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.enchantments;

import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

@Deprecated(since = "1.20.5", forRemoval = true)
public enum EnchantmentTarget permits EnchantmentTarget$1, EnchantmentTarget$2, EnchantmentTarget$3, EnchantmentTarget$4, EnchantmentTarget$5, EnchantmentTarget$6, EnchantmentTarget$7, EnchantmentTarget$8, EnchantmentTarget$9, EnchantmentTarget$10, EnchantmentTarget$11, EnchantmentTarget$12, EnchantmentTarget$13, EnchantmentTarget$14, EnchantmentTarget$15
{
    @Deprecated(since = "1.16.1", forRemoval = true)
    ALL {
        @Override
        public boolean includes(@NotNull final Material item) {
            for (final EnchantmentTarget target : EnchantmentTarget.values()) {
                if (target != this && target.includes(item)) {
                    return true;
                }
            }
            return false;
        }
    }, 
    ARMOR {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_ARMOR.isTagged(item);
        }
    }, 
    ARMOR_FEET {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_FOOT_ARMOR.isTagged(item);
        }
    }, 
    ARMOR_LEGS {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_LEG_ARMOR.isTagged(item);
        }
    }, 
    ARMOR_TORSO {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_CHEST_ARMOR.isTagged(item);
        }
    }, 
    ARMOR_HEAD {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_HEAD_ARMOR.isTagged(item);
        }
    }, 
    WEAPON {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_MELEE_WEAPON.isTagged(item);
        }
    }, 
    TOOL {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_MINING_LOOT.isTagged(item);
        }
    }, 
    BOW {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_BOW.isTagged(item);
        }
    }, 
    FISHING_ROD {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_FISHING.isTagged(item);
        }
    }, 
    BREAKABLE {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_DURABILITY.isTagged(item);
        }
    }, 
    WEARABLE {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_EQUIPPABLE.isTagged(item);
        }
    }, 
    TRIDENT {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_TRIDENT.isTagged(item);
        }
    }, 
    CROSSBOW {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_CROSSBOW.isTagged(item);
        }
    }, 
    VANISHABLE {
        @Override
        public boolean includes(@NotNull final Material item) {
            return Tag.ITEMS_ENCHANTABLE_VANISHING.isTagged(item);
        }
    };
    
    public abstract boolean includes(@NotNull final Material p0);
    
    public boolean includes(@NotNull final ItemStack item) {
        return this.includes(item.getType());
    }
}
