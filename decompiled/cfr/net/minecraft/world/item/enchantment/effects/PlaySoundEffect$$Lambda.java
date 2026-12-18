/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.item.enchantment.effects.PlaySoundEffect;

final class PlaySoundEffect$$Lambda
implements Function3 {
    private static transient /* synthetic */ String UhTbYfnyhl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlaySoundEffect$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new PlaySoundEffect((List)object, (FloatProvider)object2, (FloatProvider)object3);
    }
}

