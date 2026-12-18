/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import java.util.function.UnaryOperator;
import net.minecraft.util.datafix.fixes.AttributeIdPrefixFix;

final class AttributeIdPrefixFix$$Lambda
implements UnaryOperator {
    private static transient /* synthetic */ String kvkCXFJogB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeIdPrefixFix$$Lambda() {
    }

    @Override
    public Object apply(Object object) {
        return AttributeIdPrefixFix.replaceId((String)object);
    }
}

