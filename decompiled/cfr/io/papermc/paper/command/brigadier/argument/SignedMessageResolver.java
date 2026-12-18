/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.chat.SignedMessage;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface SignedMessageResolver {
    public String content();

    public CompletableFuture<SignedMessage> resolveSignedMessage(String var1, CommandContext<CommandSourceStack> var2) throws CommandSyntaxException;
}

