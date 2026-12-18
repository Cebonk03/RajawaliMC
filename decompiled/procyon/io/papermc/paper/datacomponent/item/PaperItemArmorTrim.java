// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemArmorTrim(ArmorTrim impl) implements ItemArmorTrim, Handleable<ArmorTrim> {
    @Override
    public ArmorTrim getHandle() {
        return this.impl;
    }
    
    @Override
    public org.bukkit.inventory.meta.trim.ArmorTrim armorTrim() {
        return new org.bukkit.inventory.meta.trim.ArmorTrim(CraftTrimMaterial.minecraftHolderToBukkit(this.impl.material()), CraftTrimPattern.minecraftHolderToBukkit(this.impl.pattern()));
    }
    
    static final class BuilderImpl implements Builder
    {
        private org.bukkit.inventory.meta.trim.ArmorTrim armorTrim;
        
        BuilderImpl(final org.bukkit.inventory.meta.trim.ArmorTrim armorTrim) {
            this.armorTrim = armorTrim;
        }
        
        @Override
        public Builder armorTrim(final org.bukkit.inventory.meta.trim.ArmorTrim armorTrim) {
            this.armorTrim = armorTrim;
            return this;
        }
        
        @Override
        public ItemArmorTrim build() {
            return new PaperItemArmorTrim(new ArmorTrim(CraftTrimMaterial.bukkitToMinecraftHolder(this.armorTrim.getMaterial()), CraftTrimPattern.bukkitToMinecraftHolder(this.armorTrim.getPattern())));
        }
    }
}
