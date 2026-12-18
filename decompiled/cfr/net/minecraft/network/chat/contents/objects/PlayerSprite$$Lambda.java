/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents.objects;

import java.util.function.BiFunction;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;

final class PlayerSprite$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String UWOMJRtFkP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerSprite$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PlayerSprite((ResolvableProfile)object, (Boolean)object2);
    }
}

