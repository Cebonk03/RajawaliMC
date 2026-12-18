// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.tree.CommandNode;
import java.util.function.Predicate;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.tree.ArgumentCommandNode;

public class WrappedArgumentCommandNode<NMS, API> extends ArgumentCommandNode<CommandSourceStack, NMS>
{
    private final ArgumentType<API> pureArgumentType;
    
    public WrappedArgumentCommandNode(final String name, final ArgumentType<API> pureArgumentType, final ArgumentType<NMS> nmsNativeType, final Command<CommandSourceStack> command, final Predicate<CommandSourceStack> requirement, final CommandNode<CommandSourceStack> redirect, final RedirectModifier<CommandSourceStack> modifier, final boolean forks, final SuggestionProvider<CommandSourceStack> customSuggestions) {
        super(name, nmsNativeType, command, requirement, redirect, modifier, forks, customSuggestions);
        if (!ArgumentTypeInfos.isClassRecognized(nmsNativeType.getClass())) {
            throw new IllegalArgumentException("Unexpected argument type was passed: " + String.valueOf(nmsNativeType.getClass()) + ". This should be an NMS type!");
        }
        this.pureArgumentType = pureArgumentType;
    }
    
    @Override
    public void parse(final StringReader reader, final CommandContextBuilder<CommandSourceStack> contextBuilder) throws CommandSyntaxException {
        final int start = reader.getCursor();
        final API result = this.pureArgumentType.parse(reader, contextBuilder.getSource());
        final ParsedArgument<CommandSourceStack, API> parsed = new ParsedArgument<CommandSourceStack, API>(start, reader.getCursor(), result);
        contextBuilder.withArgument(this.getName(), parsed);
        contextBuilder.withNode((CommandNode<CommandSourceStack>)this, parsed.getRange());
    }
}
