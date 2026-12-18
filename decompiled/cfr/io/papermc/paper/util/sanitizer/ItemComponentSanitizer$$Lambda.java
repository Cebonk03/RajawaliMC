/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util.sanitizer;

import io.papermc.paper.util.sanitizer.ItemComponentSanitizer;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.alchemy.PotionContents;

final class ItemComponentSanitizer$$Lambda
implements UnaryOperator {
    private static transient /* synthetic */ String UKsMHanzmU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemComponentSanitizer$$Lambda() {
    }

    @Override
    public Object apply(Object object) {
        return ItemComponentSanitizer.sanitizePotionContents((PotionContents)object);
    }
}

