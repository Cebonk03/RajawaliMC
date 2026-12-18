/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import java.util.function.Function;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ChangeItemDamage;

final class ChangeItemDamage$$Lambda
implements Function {
    private static transient /* synthetic */ String yALjZLHSkb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChangeItemDamage$$Lambda() {
    }

    public Object apply(Object object) {
        return new ChangeItemDamage((LevelBasedValue)object);
    }
}

