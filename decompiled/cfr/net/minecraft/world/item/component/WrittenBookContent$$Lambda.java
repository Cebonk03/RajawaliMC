/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;

final class WrittenBookContent$$Lambda
implements Function5 {
    private static transient /* synthetic */ String IWwDrFyyGp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WrittenBookContent$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new WrittenBookContent((Filterable)object, (String)object2, (Integer)object3, (List)object4, (Boolean)object5);
    }
}

