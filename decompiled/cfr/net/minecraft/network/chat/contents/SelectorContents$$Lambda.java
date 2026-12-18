/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.contents.SelectorContents;

final class SelectorContents$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String eblnRMiEFc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SelectorContents$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SelectorContents((SelectorPattern)object, (Optional)object2);
    }
}

