/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

final class SnbtGrammar$$Lambda
implements Rule.RuleAction {
    private final Atom arg$1;
    private final DynamicOps arg$2;
    private final Atom arg$3;
    private final Atom arg$4;
    private static transient /* synthetic */ String BJrKnsQCkq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SnbtGrammar$$Lambda(Atom atom, DynamicOps dynamicOps, Atom atom2, Atom atom3) {
        this.arg$1 = atom;
        this.arg$2 = dynamicOps;
        this.arg$3 = atom2;
        this.arg$4 = atom3;
    }

    public Object run(ParseState parseState) {
        return SnbtGrammar.lambda$createParser$26(this.arg$1, this.arg$2, this.arg$3, this.arg$4, parseState);
    }
}

