/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity.trialspawner;

import com.mojang.datafixers.util.Function9;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;

final class TrialSpawnerConfig$$Lambda
implements Function9 {
    private static transient /* synthetic */ String HjQWSfgram = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrialSpawnerConfig$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9) {
        return new TrialSpawnerConfig((Integer)object, ((Float)object2).floatValue(), ((Float)object3).floatValue(), ((Float)object4).floatValue(), ((Float)object5).floatValue(), (Integer)object6, (WeightedList)object7, (WeightedList)object8, (ResourceKey)object9);
    }
}

