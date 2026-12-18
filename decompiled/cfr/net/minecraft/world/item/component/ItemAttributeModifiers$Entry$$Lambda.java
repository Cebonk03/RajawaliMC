/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

final class ItemAttributeModifiers$Entry$$Lambda
implements Function4 {
    private static transient /* synthetic */ String MdpotZYulX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemAttributeModifiers$Entry$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new ItemAttributeModifiers.Entry((Holder)object, (AttributeModifier)object2, (EquipmentSlotGroup)object3, (ItemAttributeModifiers.Display)object4);
    }
}

