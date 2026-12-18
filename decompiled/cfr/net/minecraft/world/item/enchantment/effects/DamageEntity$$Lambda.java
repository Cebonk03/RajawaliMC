/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.DamageEntity;

final class DamageEntity$$Lambda
implements Function3 {
    private static transient /* synthetic */ String zikjsIQZci = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageEntity$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new DamageEntity((LevelBasedValue)object, (LevelBasedValue)object2, (Holder)object3);
    }
}

