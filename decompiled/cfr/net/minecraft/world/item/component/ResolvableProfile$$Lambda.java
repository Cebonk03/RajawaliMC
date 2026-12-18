/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

final class ResolvableProfile$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String vpzdCvPeIr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResolvableProfile$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return ResolvableProfile.create((Either)object, (PlayerSkin.Patch)object2);
    }
}

