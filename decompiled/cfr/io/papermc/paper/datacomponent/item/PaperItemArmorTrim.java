/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemArmorTrim;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.inventory.meta.trim.ArmorTrim;

public record PaperItemArmorTrim(net.minecraft.world.item.equipment.trim.ArmorTrim impl) implements ItemArmorTrim,
Handleable<net.minecraft.world.item.equipment.trim.ArmorTrim>
{
    private static transient /* synthetic */ String RdRnFtlHmk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.equipment.trim.ArmorTrim getHandle() {
        return this.impl;
    }

    @Override
    public ArmorTrim armorTrim() {
        return new ArmorTrim(CraftTrimMaterial.minecraftHolderToBukkit(this.impl.material()), CraftTrimPattern.minecraftHolderToBukkit(this.impl.pattern()));
    }

    static final class BuilderImpl
    implements ItemArmorTrim.Builder {
        private ArmorTrim armorTrim;
        private static transient /* synthetic */ String SRVbrQwCci = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl(ArmorTrim armorTrim) {
            this.armorTrim = armorTrim;
        }

        @Override
        public ItemArmorTrim.Builder armorTrim(ArmorTrim armorTrim) {
            this.armorTrim = armorTrim;
            return this;
        }

        @Override
        public ItemArmorTrim build() {
            return new PaperItemArmorTrim(new net.minecraft.world.item.equipment.trim.ArmorTrim(CraftTrimMaterial.bukkitToMinecraftHolder(this.armorTrim.getMaterial()), CraftTrimPattern.bukkitToMinecraftHolder(this.armorTrim.getPattern())));
        }
    }
}

