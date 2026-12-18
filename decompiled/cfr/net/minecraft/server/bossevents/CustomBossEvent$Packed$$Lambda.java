/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.bossevents;

import com.mojang.datafixers.util.Function10;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.world.BossEvent;

final class CustomBossEvent$Packed$$Lambda
implements Function10 {
    private static transient /* synthetic */ String TfKLDeHaCi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CustomBossEvent$Packed$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10) {
        return new CustomBossEvent.Packed((Component)object, (Boolean)object2, (Integer)object3, (Integer)object4, (BossEvent.BossBarColor)object5, (BossEvent.BossBarOverlay)object6, (Boolean)object7, (Boolean)object8, (Boolean)object9, (Set)object10);
    }
}

