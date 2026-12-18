/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class ChatDecorator$$Lambda
implements ChatDecorator {
    private static transient /* synthetic */ String aJunBbXZgJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChatDecorator$$Lambda() {
    }

    public CompletableFuture decorate(ServerPlayer serverPlayer, Component component) {
        return ChatDecorator.lambda$static$0(serverPlayer, component);
    }
}

