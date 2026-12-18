/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents.objects;

import java.util.function.BiFunction;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

final class AtlasSprite$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String bDFRdHZONS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AtlasSprite$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new AtlasSprite((Identifier)object, (Identifier)object2);
    }
}

