/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.predicates.AttributeModifiersPredicate;

final class AttributeModifiersPredicate$EntryPredicate$$Lambda
implements Function5 {
    private static transient /* synthetic */ String DvCuGJxXib = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeModifiersPredicate$EntryPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new AttributeModifiersPredicate.EntryPredicate((Optional)object, (Optional)object2, (MinMaxBounds.Doubles)object3, (Optional)object4, (Optional)object5);
    }
}

