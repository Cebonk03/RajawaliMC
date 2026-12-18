/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;

final class Enchantment$EnchantmentDefinition$$Lambda
implements Function8 {
    private static transient /* synthetic */ String SvXkuhhTol = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Enchantment$EnchantmentDefinition$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8) {
        return new Enchantment.EnchantmentDefinition((HolderSet)object, (Optional)object2, (Integer)object3, (Integer)object4, (Enchantment.Cost)object5, (Enchantment.Cost)object6, (Integer)object7, (List)object8);
    }
}

