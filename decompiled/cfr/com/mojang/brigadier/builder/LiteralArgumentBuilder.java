/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.brigadier.builder;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

public class LiteralArgumentBuilder<S>
extends ArgumentBuilder<S, LiteralArgumentBuilder<S>> {
    private final String literal;
    private static transient /* synthetic */ String MUTLBZCBvk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected LiteralArgumentBuilder(String literal) {
        this.literal = literal;
    }

    public static <S> LiteralArgumentBuilder<S> literal(String name) {
        return new LiteralArgumentBuilder<S>(name);
    }

    @Override
    protected LiteralArgumentBuilder<S> getThis() {
        return this;
    }

    public String getLiteral() {
        return this.literal;
    }

    @Override
    public LiteralCommandNode<S> build() {
        LiteralCommandNode result = new LiteralCommandNode(this.getLiteral(), this.getCommand(), this.getRequirement(), this.getRedirect(), this.getRedirectModifier(), this.isFork());
        for (CommandNode argument : this.getArguments()) {
            result.addChild(argument);
        }
        return result;
    }
}

