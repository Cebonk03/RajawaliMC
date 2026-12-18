/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents.objects;

import java.util.function.Function;
import net.minecraft.network.chat.contents.objects.ObjectInfo;

final class ObjectInfos$$Lambda
implements Function {
    private static transient /* synthetic */ String MTLYhIcGff = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ObjectInfos$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ObjectInfo)object).codec();
    }
}

