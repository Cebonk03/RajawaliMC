/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util.sanitizer;

import io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.component.ItemContainerContents;

final class OversizedItemComponentSanitizer$$Lambda
implements UnaryOperator {
    private static transient /* synthetic */ String iZQVyotrSL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OversizedItemComponentSanitizer$$Lambda() {
    }

    @Override
    public Object apply(Object object) {
        return OversizedItemComponentSanitizer.sanitizeItemContainerContents((ItemContainerContents)object);
    }
}

