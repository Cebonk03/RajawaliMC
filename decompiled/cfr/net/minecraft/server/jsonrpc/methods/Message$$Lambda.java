/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.server.jsonrpc.methods.Message;

final class Message$$Lambda
implements Function3 {
    private static transient /* synthetic */ String tPHnLbWoqN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Message$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new Message((Optional)object, (Optional)object2, (Optional)object3);
    }
}

