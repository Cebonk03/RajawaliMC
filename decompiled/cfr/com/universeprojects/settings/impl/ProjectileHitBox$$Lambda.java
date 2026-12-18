/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.settings.impl.ProjectileHitBox;
import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;

final class ProjectileHitBox$$Lambda
implements Consumer {
    private final String[] arg$1;
    private static transient /* synthetic */ String jUVlePlrWG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ProjectileHitBox$$Lambda(String[] stringArray) {
        this.arg$1 = stringArray;
    }

    public void accept(Object object) {
        ProjectileHitBox.lambda$updateSettings$0(this.arg$1, (EntityType)object);
    }
}

