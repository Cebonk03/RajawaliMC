/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import io.papermc.paper.annotation.DoNotUse;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ChatDecorator {
    public static final ChatDecorator PLAIN = (player, message) -> CompletableFuture.completedFuture(message);

    @Deprecated
    @DoNotUse
    public CompletableFuture<Component> decorate(@Nullable ServerPlayer var1, Component var2);

    default public CompletableFuture<Component> decorate(@Nullable ServerPlayer sender, @Nullable CommandSourceStack commandSourceStack, Component message) {
        throw new UnsupportedOperationException("Must override this implementation");
    }
}

