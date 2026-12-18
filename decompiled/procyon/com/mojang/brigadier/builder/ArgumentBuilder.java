// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.brigadier.builder;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collections;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.SingleRedirectModifier;
import java.util.Collection;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.function.Predicate;

public abstract class ArgumentBuilder<S, T extends ArgumentBuilder<S, T>>
{
    private static final Predicate<Object> DEFAULT_REQUIREMENT;
    private final RootCommandNode<S> arguments;
    private Command<S> command;
    private Predicate<S> requirement;
    private CommandNode<S> target;
    private RedirectModifier<S> modifier;
    private boolean forks;
    
    public ArgumentBuilder() {
        this.arguments = new RootCommandNode<S>();
        this.requirement = defaultRequirement();
        this.modifier = null;
    }
    
    public static <S> Predicate<S> defaultRequirement() {
        return (Predicate<S>)ArgumentBuilder.DEFAULT_REQUIREMENT;
    }
    
    protected abstract T getThis();
    
    public T then(final ArgumentBuilder<S, ?> argument) {
        if (this.target != null) {
            throw new IllegalStateException("Cannot add children to a redirected node");
        }
        this.arguments.addChild(argument.build());
        return this.getThis();
    }
    
    public T then(final CommandNode<S> argument) {
        if (this.target != null) {
            throw new IllegalStateException("Cannot add children to a redirected node");
        }
        this.arguments.addChild(argument);
        return this.getThis();
    }
    
    public Collection<CommandNode<S>> getArguments() {
        return this.arguments.getChildren();
    }
    
    public T executes(final Command<S> command) {
        this.command = command;
        return this.getThis();
    }
    
    public Command<S> getCommand() {
        return this.command;
    }
    
    public T requires(final Predicate<S> requirement) {
        this.requirement = requirement;
        return this.getThis();
    }
    
    public Predicate<S> getRequirement() {
        return this.requirement;
    }
    
    public T redirect(final CommandNode<S> target) {
        return this.forward(target, null, false);
    }
    
    public T redirect(final CommandNode<S> target, final SingleRedirectModifier<S> modifier) {
        return this.forward(target, (modifier == null) ? null : (o -> Collections.singleton((Object)modifier.apply(o))), false);
    }
    
    public T fork(final CommandNode<S> target, final RedirectModifier<S> modifier) {
        return this.forward(target, modifier, true);
    }
    
    public T forward(final CommandNode<S> target, final RedirectModifier<S> modifier, final boolean fork) {
        if (!this.arguments.getChildren().isEmpty()) {
            throw new IllegalStateException("Cannot forward a node with children");
        }
        this.target = target;
        this.modifier = modifier;
        this.forks = fork;
        return this.getThis();
    }
    
    public CommandNode<S> getRedirect() {
        return this.target;
    }
    
    public RedirectModifier<S> getRedirectModifier() {
        return this.modifier;
    }
    
    public boolean isFork() {
        return this.forks;
    }
    
    public abstract CommandNode<S> build();
    
    static {
        DEFAULT_REQUIREMENT = (s -> true);
    }
}
