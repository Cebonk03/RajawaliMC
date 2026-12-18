/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.status;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;

final class ServerStatus$$Lambda
implements Function5 {
    private static transient /* synthetic */ String ZWOniArOEX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerStatus$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new ServerStatus((Component)object, (Optional)object2, (Optional)object3, (Optional)object4, (Boolean)object5);
    }
}

