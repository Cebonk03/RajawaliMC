/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

final class BeehiveBlockEntity$Occupant$$Lambda
implements Function3 {
    private static transient /* synthetic */ String SImOhXYeed = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BeehiveBlockEntity$Occupant$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new BeehiveBlockEntity.Occupant((TypedEntityData)object, (Integer)object2, (Integer)object3);
    }
}

