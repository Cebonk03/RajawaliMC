/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.Scope;

final class ResourceOrIdArgument$$Lambda
implements Rule.SimpleRuleAction {
    private final Atom arg$1;
    private final ResourceKey arg$2;
    private final Atom arg$3;
    private static transient /* synthetic */ String WhnguuqQbK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResourceOrIdArgument$$Lambda(Atom atom, ResourceKey resourceKey, Atom atom2) {
        this.arg$1 = atom;
        this.arg$2 = resourceKey;
        this.arg$3 = atom2;
    }

    public Object run(Scope scope) {
        return ResourceOrIdArgument.lambda$createGrammar$2(this.arg$1, this.arg$2, this.arg$3, scope);
    }
}

