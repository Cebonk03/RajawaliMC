/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.item.component.MapDecorations;

final class MapDecorations$Entry$$Lambda
implements Function4 {
    private static transient /* synthetic */ String riuXGPlMTg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapDecorations$Entry$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new MapDecorations.Entry((Holder)object, (Double)object2, (Double)object3, ((Float)object4).floatValue());
    }
}

