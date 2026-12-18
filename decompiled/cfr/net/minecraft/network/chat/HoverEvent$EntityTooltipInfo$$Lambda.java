/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.EntityType;

final class HoverEvent$EntityTooltipInfo$$Lambda
implements Function3 {
    private static transient /* synthetic */ String jyLEVGXUZY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverEvent$EntityTooltipInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new HoverEvent.EntityTooltipInfo((EntityType)object, (UUID)object2, (Optional)object3);
    }
}

