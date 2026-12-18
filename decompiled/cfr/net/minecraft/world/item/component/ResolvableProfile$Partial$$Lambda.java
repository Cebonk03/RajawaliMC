/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.world.item.component.ResolvableProfile;

final class ResolvableProfile$Partial$$Lambda
implements Function3 {
    private static transient /* synthetic */ String ipNKwZNNqS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResolvableProfile$Partial$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ResolvableProfile.Partial((Optional)object, (Optional)object2, (PropertyMap)object3);
    }
}

