// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.chat.SignedMessage;
import java.util.concurrent.CompletableFuture;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface SignedMessageResolver
{
    String content();
    
    CompletableFuture<SignedMessage> resolveSignedMessage(final String p0, final CommandContext<CommandSourceStack> p1) throws CommandSyntaxException;
}
