/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.Enchantable;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperEnchantable(net.minecraft.world.item.enchantment.Enchantable impl) implements Enchantable,
Handleable<net.minecraft.world.item.enchantment.Enchantable>
{
    private static transient /* synthetic */ String QMbyFsgjwD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.enchantment.Enchantable getHandle() {
        return this.impl;
    }

    @Override
    public int value() {
        return this.impl.value();
    }
}

