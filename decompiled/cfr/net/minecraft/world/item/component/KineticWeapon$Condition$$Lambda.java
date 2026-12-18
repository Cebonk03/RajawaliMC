/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.component.KineticWeapon;

final class KineticWeapon$Condition$$Lambda
implements Function3 {
    private static transient /* synthetic */ String kCLQCCHQZz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KineticWeapon$Condition$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new KineticWeapon.Condition((Integer)object, ((Float)object2).floatValue(), ((Float)object3).floatValue());
    }
}

