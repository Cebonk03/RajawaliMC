package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.chat.SignedMessage;
import net.minecraft.commands.arguments.MessageArgument;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record SignedMessageResolverImpl(MessageArgument.Message message) implements SignedMessageResolver {
   @Override
   public String content() {
      return this.message.text();
   }

   @Override
   public CompletableFuture<SignedMessage> resolveSignedMessage(String argumentName, CommandContext erased) throws CommandSyntaxException {
      CompletableFuture<SignedMessage> future = new CompletableFuture<>();
      MessageArgument.Message response = erased.getArgument(argumentName, SignedMessageResolverImpl.class).message;
      MessageArgument.resolveChatMessage(response, erased, argumentName, message -> future.complete(message.adventureView()));
      return future;
   }
}
