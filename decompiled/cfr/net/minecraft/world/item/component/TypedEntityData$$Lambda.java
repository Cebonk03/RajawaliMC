/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.TypedEntityData;

final class TypedEntityData$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String VhOSfsDMzS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TypedEntityData$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TypedEntityData<Object>(object, (CompoundTag)object2);
    }
}

