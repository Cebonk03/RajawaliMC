/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

final class Scoreboard$PackedScore$$Lambda
implements Function3 {
    private static transient /* synthetic */ String CbRIAbshGc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Scoreboard$PackedScore$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new Scoreboard.PackedScore((String)object, (String)object2, (Score.Packed)object3);
    }
}

