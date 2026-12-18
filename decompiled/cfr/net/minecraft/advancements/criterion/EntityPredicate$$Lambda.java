/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function16;
import java.util.Optional;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.EntityPredicate;

final class EntityPredicate$$Lambda
implements Function16 {
    private static transient /* synthetic */ String lXsoirDQSz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12, Object object13, Object object14, Object object15, Object object16) {
        return new EntityPredicate((Optional)object, (Optional)object2, (Optional)object3, (EntityPredicate.LocationWrapper)object4, (Optional)object5, (Optional)object6, (Optional)object7, (Optional)object8, (Optional)object9, (Optional)object10, (Optional)object11, (Optional)object12, (Optional)object13, (Optional)object14, (Optional)object15, (DataComponentMatchers)object16);
    }
}

