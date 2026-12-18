/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ApplyEntityImpulse;
import net.minecraft.world.phys.Vec3;

final class ApplyEntityImpulse$$Lambda
implements Function3 {
    private static transient /* synthetic */ String dZSGiXIAXO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ApplyEntityImpulse$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ApplyEntityImpulse((Vec3)object, (Vec3)object2, (LevelBasedValue)object3);
    }
}

