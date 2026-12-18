/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.damagesource;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DeathMessageType;

final class DamageType$$Lambda
implements Function5 {
    private static transient /* synthetic */ String AMwWNtYAtJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageType$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DamageType((String)object, (DamageScaling)object2, ((Float)object3).floatValue(), (DamageEffects)object4, (DeathMessageType)object5);
    }
}

