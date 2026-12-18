/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.CommonButtonData;

final class CommonButtonData$$Lambda
implements Function3 {
    private static transient /* synthetic */ String xixLPfiuUq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CommonButtonData$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new CommonButtonData((Component)object, (Optional)object2, (Integer)object3);
    }
}

