/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

final class Enchantment$$Lambda
implements Function4 {
    private static transient /* synthetic */ String tjIWUTOAjc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Enchantment$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new Enchantment((Component)object, (Enchantment.EnchantmentDefinition)object2, (HolderSet)object3, (DataComponentMap)object4);
    }
}

