/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.equipment;

import com.mojang.datafixers.util.Function11;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;

final class Equippable$$Lambda
implements Function11 {
    private static transient /* synthetic */ String YfJmyKJNsd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Equippable$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11) {
        return new Equippable((EquipmentSlot)object, (Holder)object2, (Optional)object3, (Optional)object4, (Optional)object5, (Boolean)object6, (Boolean)object7, (Boolean)object8, (Boolean)object9, (Boolean)object10, (Holder)object11);
    }
}

