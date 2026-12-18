/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.network.chat.ChatTypeDecoration;
import net.minecraft.network.chat.Style;

final class ChatTypeDecoration$$Lambda
implements Function3 {
    private static transient /* synthetic */ String UONDYaKlDW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChatTypeDecoration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ChatTypeDecoration((String)object, (List)object2, (Style)object3);
    }
}

