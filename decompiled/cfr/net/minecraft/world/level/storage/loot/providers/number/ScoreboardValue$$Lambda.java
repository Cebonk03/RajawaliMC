/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.storage.loot.providers.number.ScoreboardValue;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;

final class ScoreboardValue$$Lambda
implements Function3 {
    private static transient /* synthetic */ String NEIlZwmOql = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ScoreboardValue$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ScoreboardValue((ScoreboardNameProvider)object, (String)object2, ((Float)object3).floatValue());
    }
}

