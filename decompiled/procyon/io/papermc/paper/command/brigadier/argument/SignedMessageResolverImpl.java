// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import net.minecraft.network.chat.PlayerChatMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.kyori.adventure.chat.SignedMessage;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.MessageArgument;
import org.jspecify.annotations.NullMarked;

@NullMarked
record SignedMessageResolverImpl(MessageArgument.Message message) implements SignedMessageResolver {
    @Override
    public String content() {
        return this.message.text();
    }
    
    @Override
    public CompletableFuture<SignedMessage> resolveSignedMessage(final String argumentName, final CommandContext erased) throws CommandSyntaxException {
        final CompletableFuture<SignedMessage> future = new CompletableFuture<SignedMessage>();
        final MessageArgument.Message response = erased.getArgument(argumentName, SignedMessageResolverImpl.class).message;
        MessageArgument.resolveChatMessage(response, erased, argumentName, message -> future.complete(message.adventureView()));
        return future;
    }
}
