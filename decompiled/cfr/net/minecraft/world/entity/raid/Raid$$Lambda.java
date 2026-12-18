/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.raid;

import com.mojang.datafixers.util.Function13;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.raid.Raid;

final class Raid$$Lambda
implements Function13 {
    private static transient /* synthetic */ String FatEoixOpG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Raid$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12, Object object13) {
        return new Raid((Boolean)object, (Boolean)object2, (Long)object3, (Integer)object4, (Integer)object5, (Integer)object6, (Integer)object7, ((Float)object8).floatValue(), (Integer)object9, (Raid.RaidStatus)object10, (BlockPos)object11, (Set)object12, (Optional)object13);
    }
}

