/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog.action;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.action.ActionTypes;

final class ActionTypes$$Lambda
implements BiConsumer {
    private final Registry arg$1;
    private static transient /* synthetic */ String TlqsOAfWka = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ActionTypes$$Lambda(Registry registry) {
        this.arg$1 = registry;
    }

    public void accept(Object object, Object object2) {
        ActionTypes.lambda$bootstrap$0(this.arg$1, (ClickEvent.Action)object, (MapCodec)object2);
    }
}

