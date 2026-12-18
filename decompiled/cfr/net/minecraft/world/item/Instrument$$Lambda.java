/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Instrument;

final class Instrument$$Lambda
implements Function4 {
    private static transient /* synthetic */ String TLpqVHsuaF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Instrument$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new Instrument((Holder)object, ((Float)object2).floatValue(), ((Float)object3).floatValue(), (Component)object4);
    }
}

