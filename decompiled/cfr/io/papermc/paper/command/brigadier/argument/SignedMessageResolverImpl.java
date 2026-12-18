/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.argument.SignedMessageResolver;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.chat.SignedMessage;
import net.minecraft.commands.arguments.MessageArgument;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record SignedMessageResolverImpl(MessageArgument.Message message) implements SignedMessageResolver
{
    private static transient /* synthetic */ String sTptEzapjh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String content() {
        return this.message.text();
    }

    public CompletableFuture<SignedMessage> resolveSignedMessage(String argumentName, CommandContext erased) throws CommandSyntaxException {
        CompletableFuture<SignedMessage> future = new CompletableFuture<SignedMessage>();
        MessageArgument.Message response = erased.getArgument((String)argumentName, SignedMessageResolverImpl.class).message;
        MessageArgument.resolveChatMessage(response, erased, argumentName, message -> future.complete(message.adventureView()));
        return future;
    }
}

