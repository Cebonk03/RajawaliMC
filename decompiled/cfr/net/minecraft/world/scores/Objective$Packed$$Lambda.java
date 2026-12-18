/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

final class Objective$Packed$$Lambda
implements Function6 {
    private static transient /* synthetic */ String MwKLfRlDkI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Objective$Packed$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new Objective.Packed((String)object, (ObjectiveCriteria)object2, (Component)object3, (ObjectiveCriteria.RenderType)object4, (Boolean)object5, (Optional)object6);
    }
}

