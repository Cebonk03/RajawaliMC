/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarverDebugSettings;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

final class CarverConfiguration$$Lambda
implements Function6 {
    private static transient /* synthetic */ String lNqoLpuQEl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CarverConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new CarverConfiguration(((Float)object).floatValue(), (HeightProvider)object2, (FloatProvider)object3, (VerticalAnchor)object4, (CarverDebugSettings)object5, (HolderSet)object6);
    }
}

