/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;
import net.minecraft.world.item.component.KineticWeapon;

final class KineticWeapon$$Lambda
implements Function9 {
    private static transient /* synthetic */ String lWNonciAxt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KineticWeapon$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9) {
        return new KineticWeapon((Integer)object, (Integer)object2, (Optional)object3, (Optional)object4, (Optional)object5, ((Float)object6).floatValue(), ((Float)object7).floatValue(), (Optional)object8, (Optional)object9);
    }
}

