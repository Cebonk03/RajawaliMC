/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import com.mojang.datafixers.util.Function10;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;

final class TestData$$Lambda
implements Function10 {
    private static transient /* synthetic */ String UDychltCyY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TestData$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10) {
        return new TestData<Holder>((Holder)object, (Identifier)object2, (Integer)object3, (Integer)object4, (Boolean)object5, (Rotation)object6, (Boolean)object7, (Integer)object8, (Integer)object9, (Boolean)object10);
    }
}

