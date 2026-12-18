/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.internal.parser.node;

import java.util.function.IntPredicate;
import net.kyori.adventure.text.minimessage.internal.parser.node.TextNode;

final class TextNode$$Lambda
implements IntPredicate {
    private static transient /* synthetic */ String CxrDVZZwau = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TextNode$$Lambda() {
    }

    @Override
    public boolean test(int n) {
        return TextNode.isEscape(n);
    }
}

