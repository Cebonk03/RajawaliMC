/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments.item;

import net.minecraft.commands.arguments.item.ComponentPredicateParser;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

final class ComponentPredicateParser$$Lambda
implements Rule.RuleAction {
    private final Atom arg$1;
    private final Atom arg$2;
    private final ComponentPredicateParser.Context arg$3;
    private final Atom arg$4;
    private static transient /* synthetic */ String trJvoglDNs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ComponentPredicateParser$$Lambda(Atom atom, Atom atom2, ComponentPredicateParser.Context context, Atom atom3) {
        this.arg$1 = atom;
        this.arg$2 = atom2;
        this.arg$3 = context;
        this.arg$4 = atom3;
    }

    public Object run(ParseState parseState) {
        return ComponentPredicateParser.lambda$createGrammar$9(this.arg$1, this.arg$2, this.arg$3, this.arg$4, parseState);
    }
}

