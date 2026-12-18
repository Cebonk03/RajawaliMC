/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.JukeboxSong;

final class JukeboxSong$$Lambda
implements Function4 {
    private static transient /* synthetic */ String HZVodVqrdb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JukeboxSong$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new JukeboxSong((Holder)object, (Component)object2, ((Float)object3).floatValue(), (Integer)object4);
    }
}

