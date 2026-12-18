/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.advancements.criterion.GameTypePredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.PlayerPredicate;

final class PlayerPredicate$$Lambda
implements Function7 {
    private static transient /* synthetic */ String ZNaoybLLXt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7) {
        return new PlayerPredicate((MinMaxBounds.Ints)object, (GameTypePredicate)object2, (List)object3, (Object2BooleanMap)object4, (Map)object5, (Optional)object6, (Optional)object7);
    }
}

