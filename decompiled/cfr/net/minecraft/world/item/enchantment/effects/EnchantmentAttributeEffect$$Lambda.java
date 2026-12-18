/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;

final class EnchantmentAttributeEffect$$Lambda
implements Function4 {
    private static transient /* synthetic */ String HopHeSFeQF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentAttributeEffect$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new EnchantmentAttributeEffect((Identifier)object, (Holder)object2, (LevelBasedValue)object3, (AttributeModifier.Operation)object4);
    }
}

