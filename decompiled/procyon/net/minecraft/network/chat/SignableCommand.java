// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import com.mojang.brigadier.tree.CommandNode;
import java.util.Iterator;
import com.mojang.brigadier.context.ParsedArgument;
import net.minecraft.commands.arguments.SignedArgument;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.context.ParsedCommandNode;
import java.util.ArrayList;
import com.mojang.brigadier.context.CommandContextBuilder;
import java.util.Collection;
import com.mojang.brigadier.ParseResults;
import java.util.List;

record SignableCommand<S>(List<Argument<S>> arguments) {
    public static <S> boolean hasSignableArguments(final ParseResults<S> parseResults) {
        return !of(parseResults).arguments().isEmpty();
    }
    
    public static <S> SignableCommand<S> of(final ParseResults<S> results) {
        final String string = results.getReader().getString();
        CommandContextBuilder<S> commandContextBuilder;
        final CommandContextBuilder<S> context = commandContextBuilder = results.getContext();
        final List<Argument<S>> list = collectArguments(string, context);
        CommandContextBuilder<S> commandContextBuilder2;
        while ((commandContextBuilder2 = commandContextBuilder.getChild()) != null && commandContextBuilder2.getRootNode() != context.getRootNode()) {
            list.addAll(collectArguments(string, commandContextBuilder2));
            commandContextBuilder = commandContextBuilder2;
        }
        return new SignableCommand<S>(list);
    }
    
    private static <S> List<Argument<S>> collectArguments(final String key, final CommandContextBuilder<S> contextBuilder) {
        final List<Argument<S>> list = new ArrayList<Argument<S>>();
        for (final ParsedCommandNode<S> parsedCommandNode : contextBuilder.getNodes()) {
            final CommandNode<S> node = parsedCommandNode.getNode();
            if (node instanceof ArgumentCommandNode) {
                final ArgumentCommandNode<S, ?> argumentCommandNode = (ArgumentCommandNode<S, ?>)node;
                if (!(argumentCommandNode.getType() instanceof SignedArgument)) {
                    continue;
                }
                final ParsedArgument<S, ?> parsedArgument = contextBuilder.getArguments().get(argumentCommandNode.getName());
                if (parsedArgument == null) {
                    continue;
                }
                final String string = parsedArgument.getRange().get(key);
                list.add(new Argument<S>(argumentCommandNode, string));
            }
        }
        return list;
    }
    
    public Argument<S> getArgument(final String argument) {
        for (final Argument<S> argument2 : this.arguments) {
            if (argument.equals(argument2.name())) {
                return argument2;
            }
        }
        return null;
    }
    
    record Argument<S>(ArgumentCommandNode<S, ?> node, String value) {
        public String name() {
            return this.node.getName();
        }
    }
}
