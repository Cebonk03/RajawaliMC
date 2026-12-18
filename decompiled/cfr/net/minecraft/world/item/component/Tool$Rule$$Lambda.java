/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.component.Tool;

final class Tool$Rule$$Lambda
implements Function3 {
    private static transient /* synthetic */ String fOvUgYXjhB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Tool$Rule$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new Tool.Rule((HolderSet)object, (Optional)object2, (Optional)object3);
    }
}

