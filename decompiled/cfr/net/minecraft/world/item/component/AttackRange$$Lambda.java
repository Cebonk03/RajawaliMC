/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function6;
import net.minecraft.world.item.component.AttackRange;

final class AttackRange$$Lambda
implements Function6 {
    private static transient /* synthetic */ String atwmWfTXFr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttackRange$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new AttackRange(((Float)object).floatValue(), ((Float)object2).floatValue(), ((Float)object3).floatValue(), ((Float)object4).floatValue(), ((Float)object5).floatValue(), ((Float)object6).floatValue());
    }
}

