/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage;

import java.util.function.Predicate;
import net.kyori.adventure.text.minimessage.MiniMessageParser;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

final class MiniMessageParser$$Lambda
implements Predicate {
    private final TagResolver arg$1;
    private static transient /* synthetic */ String KUfVjQbpUl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MiniMessageParser$$Lambda(TagResolver tagResolver) {
        this.arg$1 = tagResolver;
    }

    public boolean test(Object object) {
        return MiniMessageParser.lambda$parseToTree$4(this.arg$1, (String)object);
    }
}

